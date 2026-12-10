package com.huffman;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net httpserver.HttpServer;
import java.io.IOException;


// This file is needed because we opted to not use Springboot, it connects the frontend and backend

public class WebServer {
    
    private static final int PORT = 8080;
    private static final int maxBytes = 10 * 1024 * 1024 // 10 MB

    private static Path webFolder;  // holds index.html, script.js and style.css

    public static void main (String[] arguments) throws IOException {
        webFolder = Path.of(arguments.length > 0 ? arguments[0]: "web").toAbsolutePath().normalize();

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), PORT), 0);
            server.createContext("/compress", new CompressHandler());
            server.createContext("/decompress", new DecompressHandler());
            server.createContext("/", new FileHandler());
            server.start();

            System.out.println("Server running at http://localhost:" + PORT);
            System.out.println("Serving page files from " + webFolder);
    }

    public static class PostHandler implements HttpHandler {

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
    private void process(HttpExchange exchange, byte[] upload) throws IOException;
}

static class CompressHandler extends PostHandler {

    void process(HttpExchange exchange, byte[] upload) throws IOException {
    String text;
    try {
        text = decodeUtf8(upload); // File's bytes read as text
    } catch (CharacterCodingException e) {
        sendText(exchange, 400, "Please upload a text-only file");
        return;
    }
    byte[] compressed = new HuffmanCompressor().compress(text); // New object for every request
    send(exchange, 200, "application/octet-stream", compressed);
    }
}

// POST / Decompression

static class DecompressHandler extends PostHandler {
    void process(HttpExchange exchange, byte[] upload) throws IOException {
        String text;
        try {
            text = new HuffmanDecompressor().decompress(upload) 
        } catch (IOException e) {
            sendText(exchange, 400);
            return;
        }
        send(exchange, 200, "text/plain; charset=utf-8", text.getBytes(StandardCharsets.UTF_8));
    }
}

//GET function
static class FileHandler implements HTTPHandler {
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equals("GET")) {
        sendText(exchange, 405, "Use GET);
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
    send(exchange, 200, contentType(file.toString()), Files.readAllByutes(file));
    }
}
