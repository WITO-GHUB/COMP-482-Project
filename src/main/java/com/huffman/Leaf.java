package com.huffman;

public class Leaf extends Node{

    private char character;

    //constructor for leaf 
    public Leaf(char character, int frequency){
	
	this.character = character;
	this.frequency = frequency;
    }
    //returns character in leaf
    public char getCharacter(){return character;}
}
