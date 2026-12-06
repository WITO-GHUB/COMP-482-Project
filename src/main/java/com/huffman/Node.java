package com.huffman;


public class Node implements Comparable<Node>{

    protected int frequency;
    protected Node right;
    protected Node left;



    public Node(){} //empty  constructor

    //constructor for a node w/ frequency

    public Node(int frequency){
        
        this.frequency = frequency;
        this.right = null;
        this.left = null;
    }
    //constructor for combining nodes

    public Node(Node left, Node right){
        this.left = left;
        this.right = right;
        this.frequency = left.frequency + right.frequency;
    }
    //comparing nodes based on frequency
    public int compareTo(Node other){
	if(this.frequency < other.frequency){
	    return -1;
	}
	else if(this.frequency > other.frequency){
	    return 1;
	}
	else {return 0;}
    }
    public int getFrequency(){return frequency;}
    public Node getLeft(){return left;}
    public Node getRight(){return right;}
}
