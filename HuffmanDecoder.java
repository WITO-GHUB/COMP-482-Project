package com.huffman;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HuffmanDecoder {

    /**
     * Decompresses a self-contained compressed byte[] (written by Main / HuffmanCompressor)
     * back into the original raw byte[] so Files.write() can restore the exact original file.
     *
     * Expected compressed byte[] layout:
     * [int originalCharCount][int uniqueCharCount][char + int freq pairs...][packed Huffman bitstream]
     */
    public static byte[] decompress(byte[] compressed) throws IOException {
        if (compressed == null || compressed.length == 0) {
            return new byte[0];
        }

        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(compressed))) {
            // 1. Read original character count (prevents decoding padding bits in the final byte)
            int originalLength = in.readInt();
            if (originalLength == 0) {
                return new byte[0];
            }

            // 2. Read the frequency table header
            int uniqueChars = in.readInt();
            Map<Character, Integer> freqMap = new HashMap<>();
            for (int i = 0; i < uniqueChars; i++) {
                char ch = in.readChar();
                int freq = in.readInt();
                freqMap.put(ch, freq);
            }

            // 3. Rebuild the exact same Huffman Tree using Winter's static buildTree method
            Node root = HuffmanCompressor.buildTree(freqMap);

            // 4. Read the remaining packed payload bytes
            byte[] payload = in.readAllBytes();

            // 5. Decode bits back into the original string and return UTF-8 bytes
            String restored = decodeBits(payload, root, originalLength);
            return restored.getBytes(StandardCharsets.UTF_8);
        }
    }

    /**
     * Walks the Huffman tree bit-by-bit (MSB to LSB) until originalLength characters are recovered.
     */
    private static String decodeBits(byte[] payload, Node root, int originalLength) {
        // Edge case: file contained only 1 unique character (e.g., "aaaa")
        if (root instanceof Leaf) {
            Leaf singleLeaf = (Leaf) root;
            return String.valueOf(singleLeaf.character).repeat(originalLength);
        }

        StringBuilder decoded = new StringBuilder(originalLength);
        Node current = root;

        for (byte b : payload) {
            for (int bitIndex = 7; bitIndex >= 0; bitIndex--) {
                if (decoded.length() == originalLength) {
                    return decoded.toString(); // Stop before reading trailing padding bits
                }

                int bit = (b >> bitIndex) & 1;
                current = (bit == 0) ? current.left : current.right;

                if (current instanceof Leaf) {
                    decoded.append(((Leaf) current).character);
                    current = root; // Reset to root for next symbol
                }
            }
        }

        return decoded.toString();
    }
}