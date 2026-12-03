package com.usfq.proyectofinal.estructuras.huffman;

/**
 * Nodo del árbol de Huffman: símbolo (solo en hojas), frecuencia e hijos.
 * Implementa Comparable por frecuencia para poder usarse directamente
 * como clave en la cola de prioridad mínima (TDA.HeapPriorityQueue).
 */
public class NodoHuffman implements Comparable<NodoHuffman> {

    private final Character simbolo; // null en nodos internos
    private final int frecuencia;
    private final NodoHuffman izquierdo;
    private final NodoHuffman derecho;

    /** Construye una hoja para un símbolo del texto. */
    public NodoHuffman(Character simbolo, int frecuencia) {
        this.simbolo = simbolo;
        this.frecuencia = frecuencia;
        this.izquierdo = null;
        this.derecho = null;
    }

    /** Construye un nodo interno a partir de dos subárboles. */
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
