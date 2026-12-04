package com.usfq.proyectofinal.estructuras.trie;

import TDA.ChainHashMap;
import TDA.DoublyLinkedList;
import TDA.Map;
import com.usfq.proyectofinal.modelo.Documento;

public class NodoTrie {

    private final Map<Character, NodoTrie> hijos;
    private boolean finDePalabra;
    private final DoublyLinkedList<Documento> documentos;

    public NodoTrie() {
        this.hijos = new ChainHashMap<>();
        this.finDePalabra = false;
        this.documentos = new DoublyLinkedList<>();
    }

    public Map<Character, NodoTrie> getHijos() {
        return hijos;
    }

    public boolean esFinDePalabra() {
        return finDePalabra;
    }

    public void marcarFinDePalabra() {
        this.finDePalabra = true;
    }

    public DoublyLinkedList<Documento> getDocumentos() {
        return documentos;
    }

    public void agregarDocumento(Documento documento) {
        documentos.addLast(documento);
    }
}
