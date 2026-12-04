package com.usfq.proyectofinal.estructuras.trie;

import TDA.ChainHashMap;
import TDA.DoublyLinkedList;
import TDA.Map;
import com.usfq.proyectofinal.modelo.Documento;

public class TrieDocumentos {

    private final NodoTrie raiz;

    public TrieDocumentos() {
        this.raiz = new NodoTrie();
    }

    public static String normalizar(String texto) {
        String minusculas = texto.toLowerCase();
        StringBuilder normalizado = new StringBuilder(minusculas.length());
        for (int i = 0; i < minusculas.length(); i++) {
            normalizado.append(quitarTilde(minusculas.charAt(i)));
        }
        return normalizado.toString();
    }

    private static char quitarTilde(char c) {
        switch (c) {
            case 'á': return 'a';
            case 'é': return 'e';
            case 'í': return 'i';
            case 'ó': return 'o';
            case 'ú': return 'u';
            case 'ü': return 'u';
            default: return c;
        }
    }

    public void indexarDocumento(Documento documento) {
        String contenido = documento.getContenido();
        Map<String, Boolean> palabrasVistas = new ChainHashMap<>();
        StringBuilder palabraActual = new StringBuilder();

        for (int i = 0; i <= contenido.length(); i++) {
            char c = (i < contenido.length()) ? contenido.charAt(i) : ' ';
            if (Character.isLetter(c)) {
                palabraActual.append(c);
                continue;
            }
            if (palabraActual.length() > 0) {
                String palabra = normalizar(palabraActual.toString());
                if (palabrasVistas.get(palabra) == null) {
                    insertarPalabra(palabra, documento);
                    palabrasVistas.put(palabra, Boolean.TRUE);
                }
                palabraActual.setLength(0);
            }
        }
    }

    private void insertarPalabra(String palabra, Documento documento) {
        NodoTrie actual = raiz;
        for (int i = 0; i < palabra.length(); i++) {
            char c = palabra.charAt(i);
            NodoTrie siguiente = actual.getHijos().get(c);
            if (siguiente == null) {
                siguiente = new NodoTrie();
                actual.getHijos().put(c, siguiente);
            }
            actual = siguiente;
        }
        actual.marcarFinDePalabra();
        actual.agregarDocumento(documento);
    }

    public Map<Integer, Documento> buscarPorPrefijo(String prefijo) {
        Map<Integer, Documento> resultado = new ChainHashMap<>();
        String prefijoNormalizado = normalizar(prefijo);

        NodoTrie nodo = raiz;
        for (int i = 0; i < prefijoNormalizado.length(); i++) {
            char c = prefijoNormalizado.charAt(i);
            nodo = nodo.getHijos().get(c);
            if (nodo == null) {
                return resultado;
            }
        }
        recolectarDocumentos(nodo, resultado);
        return resultado;
    }

    private void recolectarDocumentos(NodoTrie nodo, Map<Integer, Documento> resultado) {
        if (nodo.esFinDePalabra()) {
            agregarListaAResultado(nodo.getDocumentos(), resultado);
        }
        for (Character c : nodo.getHijos().keySet()) {
            recolectarDocumentos(nodo.getHijos().get(c), resultado);
        }
    }

    private void agregarListaAResultado(DoublyLinkedList<Documento> documentos, Map<Integer, Documento> resultado) {
        int total = documentos.size();
        for (int i = 0; i < total; i++) {
            Documento d = documentos.removeFirst();
            resultado.put(d.getId(), d);
            documentos.addLast(d);
        }
    }
}
