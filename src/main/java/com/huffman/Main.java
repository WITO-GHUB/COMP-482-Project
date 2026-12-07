package com.huffman;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


/*
    arguments[] - input filename, arguments[0] = file to be compressed, arguments[1] = new file, data compressed
    byte[] - array to store bytes from files
*/

public class Main {
    public static void main(String[] arguments) throws IOException {
        if(arguments[0].endsWith(".huff")) {
        byte[] compressed = HuffmanCompressor.compress(original); // Will call compress method within HuffmanCompressor class (NOT YET BUILT) to compress byte[] original
        String recreation = new HuffmanDecompressor().decompress(compressed); // Recreates the original text
        Files.write(Path.of(arguments[1]), compressed); // Writes compressed bytes into new file 
    } else {
        String original = Files.readString(Path.of(arguments[0])); // Reads file as text
        byte[] compressed = new HuffmanCompressor().compress(original); // Compresses text into bytes
        Files.write(Path.of(arguments[1]), compressed); // Writes compressed bytes into a new file
        }
    }
}
