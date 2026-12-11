package com.huffman;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

// This file is needed because we opted to not use Springboot, it connects the frontend and backend

public class WebServer {
    
    private static final int PORT = 8080;
    private static final int maxBytes = 10 * 1024 * 1024; // 10 MB

    private static Path webFolder;  // holds index.html, script.js and style.css

    public static void main (String[] arguments) throws IOException {
        webFolder = Path.of(arguments.length > 0 ? arguments[0]: "web").toAbsolutePath().normalize();

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), PORT), 0);
            server.createContext("/compress", new CompressHandler());
            server.createContext("/decompress", new DecompressHandler());
            server.createContext("/", new FileHandler());
            server.start();

            System.out.println("Server running at http://localhost:" + PORT);
    }

    abstract static class PostHandler implements HttpHandler {

        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!exchange.getRequestMethod().equals("POST")) {
                    sendText(exchange, 405, "Use POST to send a file.");
                        return;
            }
                byte[] upload = exchange.getRequestBody().readNBytes(maxBytes + 1); // Reads raw text file
                if (upload.length > maxBytes) {
                    sendText(exchange, 413, "ERROR, file is too large, please submit file 10 MB or less");
                    return;
        }
                process(exchange, upload);
            } catch (Exception e) {
                e.printStackTrace();
                try {
                sendText(exchange, 500, "ERROR 500");
                } catch (IOException ignored) {
            }
        }
    }
    abstract void process(HttpExchange exchange, byte[] upload) throws IOException;
}

// POST comrpresion
static class CompressHandler extends PostHandler {
    void process(HttpExchange exchange, byte[] upload) throws IOException {
        String text = new String(upload, StandardCharsets.UTF_8);
        byte[] compressed = new HuffmanCompressor().compress(text); // New object for every request
        send(exchange, 200, "application/octet-stream", compressed);
    }
}

// POST Decompression
static class DecompressHandler extends PostHandler {
    void process(HttpExchange exchange, byte[] upload) throws IOException {
        byte[] restored;
        try {
            restored = HuffmanDecoder.decompress(upload);
        } catch (IOException e) {
            sendText(exchange, 400, "Error with file");
            return;
        }
        send(exchange, 200, "text/plain; charset=utf-8", restored);
    }
}

//GET function
static class FileHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
        sendText(exchange, 405, "Use GET");
        return;
    }

    String requestPath = exchange.getRequestURI().getPath();
    if (requestPath.equals("/")) {
        requestPath = "/index.html";
    }

    Path file;
    try {
        file = webFolder.resolve(requestPath.substring(1)).normalize();
    } catch (InvalidPathException e) {
        sendText(exchange, 404, "Not found");
        return;
    }

    if (!file.startsWith(webFolder) || !Files.isRegularFile(file)) {
        sendText(exchange, 404, "Not found");
        return;
    }
    send(exchange, 200, contentType(file.toString()), Files.readAllBytes(file));
    }
}
// What kind of file is uploaded
private static String contentType(String fileName) {
    if (fileName.endsWith(".html")) return "text/html; charset=utf-8";
    if (fileName.endsWith(".css")) return "text/css; charset=utf-8";
    if (fileName.endsWith(".js")) return "text/javascript; charset=utf-8";
    if (fileName.endsWith(".txt")) return "text/plain; charset=utf-8";
    return "application/octet-stream";
}

private static void sendText(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, "text/plain; charset=utf-8", message.getBytes(StandardCharsets.UTF_8));
}

private static void send(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
    exchange.getResponseHeaders().set("Content-Type", contentType);
    if (body.length == 0) {
        exchange.sendResponseHeaders(status, -1); // -1 = no body
        exchange.close();
        return;
    }
    exchange.sendResponseHeaders(status, body.length);
    try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
    }
}
}