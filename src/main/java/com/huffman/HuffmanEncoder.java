package com.huffman;

import java.util.Map;
import java.io.ByteArrayOutputStream;



public class HuffmanEncoder {

    // stores the number of bits in the encoded data
    
    private int validBitCount;
    public byte[] encode(String input, Map<Character, String> huffmanCodes) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        int currentByte = 0;
        int bitsUsed = 0;
	validBitCount = 0;

	// looping through each char in the input

	for(int i = 0; i < input.length(); i++) {
	    
	    char character = input.charAt(i);
	    // get the huffman code for this character
       	    String code = huffmanCodes.get(character);
 
	    if(code == null){
	        throw new IllegalArgumentException(" missing huffman code for: " + character);
	    }

	    // loop through the binary digits in the huffman code
		
	    for(int j = 0; j < code.length(); j++){
		    
	        char bit = code.charAt(j);

		// move existing bits left to make room for the next bit
		currentByte = currentByte * 2;

		if(bit == '1'){
		    currentByte = currentByte + 1;
		}
		else if (bit != '0'){
		        
		    throw new IllegalArgumentException(" invalid huffman bit: " + bit);
		}
		bitsUsed++;
	        validBitCount++;

		//write the complete byte once we hhave 8 bits

		if(bitsUsed == 8){
		    output.write(currentByte);
		    currentByte = 0;
		    bitsUsed = 0;
		}
	    }
	}
	// place zeros around remaining bits if the last byte has less than 8 bits
	if(bitsUsed > 0){
	    while(bitsUsed < 8){
	        currentByte = currentByte * 2;
		bitsUsed++;
	    }
	    output.write(currentByte);
	}
	return output.toByteArray();
    }
    public int getValidBitCount(){
        return validBitCount;
    }
}
