package com.usfq.proyectofinal.estructuras.trie;

import TDA.ChainHashMap;
import TDA.DoublyLinkedList;
import TDA.Map;
import com.usfq.proyectofinal.modelo.Documento;

/**
 * Nodo del Trie: un hijo por carácter y, si el nodo marca el final de una
 * palabra completa, la lista de documentos donde aparece esa palabra.
 *
 * Invariante: {@link #agregarDocumento(Documento)} solo debe invocarse una
 * vez por (palabra, documento). Esa deduplicación la garantiza
 * {@link TrieDocumentos#indexarDocumento(Documento)}, porque
 * DoublyLinkedList.find() de los TDAs del curso no distingue "no encontrado"
 * de "es el último elemento", así que no es confiable para comprobar
 * duplicados.
 */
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
