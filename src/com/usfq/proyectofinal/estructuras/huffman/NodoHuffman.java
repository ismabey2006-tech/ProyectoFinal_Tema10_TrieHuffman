package com.usfq.proyectofinal.estructuras.huffman;

public class NodoHuffman implements Comparable<NodoHuffman> {

    private final Character simbolo;
    private final int frecuencia;
    private final NodoHuffman izquierdo;
    private final NodoHuffman derecho;

    public NodoHuffman(Character simbolo, int frecuencia) {
        this.simbolo = simbolo;
        this.frecuencia = frecuencia;
        this.izquierdo = null;
        this.derecho = null;
    }

    public NodoHuffman(int frecuencia, NodoHuffman izquierdo, NodoHuffman derecho) {
        this.simbolo = null;
        this.frecuencia = frecuencia;
        this.izquierdo = izquierdo;
        this.derecho = derecho;
    }

    public Character getSimbolo() {
        return simbolo;
    }

    public int getFrecuencia() {
        return frecuencia;
    }

    public NodoHuffman getIzquierdo() {
        return izquierdo;
    }

    public NodoHuffman getDerecho() {
        return derecho;
    }

    public boolean esHoja() {
        return izquierdo == null && derecho == null;
    }

    @Override
    public int compareTo(NodoHuffman otro) {
        return Integer.compare(this.frecuencia, otro.frecuencia);
    }
}
