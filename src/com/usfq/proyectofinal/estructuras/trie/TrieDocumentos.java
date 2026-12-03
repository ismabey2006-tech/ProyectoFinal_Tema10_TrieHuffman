package com.usfq.proyectofinal.estructuras.trie;

import TDA.ChainHashMap;
import TDA.DoublyLinkedList;
import TDA.Map;
import com.usfq.proyectofinal.modelo.Documento;

/**
 * Trie que indexa las PALABRAS DEL CONTENIDO de cada documento (no el
 * nombre del archivo). Cada palabra completa queda asociada a los
 * documentos donde aparece.
 *
 * Normalización: las palabras se pasan a minúsculas y se les quitan los
 * acentos de las vocales (á,é,í,ó,ú,ü -> a,e,i,o,u), de modo que la
 * búsqueda de prefijos no distinga mayúsculas/minúsculas ni tildes
 * ("Programación" y "programacion" indexan en el mismo camino). La "ñ" se
 * conserva como letra propia del español (no se convierte a "n"), porque
 * cambia el significado de la palabra. Los signos de puntuación y
 * espacios no son parte de ninguna palabra: simplemente delimitan dónde
 * empieza y termina cada token al recorrer el contenido.
 *
 * El contenido original del documento (con tildes, mayúsculas y signos)
 * nunca se modifica: solo se usa una copia normalizada para construir las
 * claves del Trie. La compresión Huffman siempre opera sobre
 * {@link Documento#getContenido()} intacto.
 */
public class TrieDocumentos {

    private final NodoTrie raiz;

    public TrieDocumentos() {
        this.raiz = new NodoTrie();
    }

    /** Minúsculas + sin tildes en vocales. La "ñ" se conserva. */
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

    /**
     * Recorre el contenido del documento, extrae cada palabra (secuencia de
     * letras separada por cualquier signo de puntuación o espacio) y la
     * inserta en el Trie asociada a este documento. Cada palabra distinta
     * del documento se inserta una sola vez, para no duplicar la
     * referencia al documento en el nodo correspondiente.
     */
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

    /**
     * Busca todos los documentos que contienen alguna palabra con el
     * prefijo dado. Devuelve un Map (id de documento -> documento) para
     * que el llamador pueda consultar size()/isEmpty() y, si hay
     * coincidencias, recorrer values(); de este modo un mismo documento
     * nunca aparece dos veces aunque varias palabras del prefijo lo
     * referencien.
     */
    public Map<Integer, Documento> buscarPorPrefijo(String prefijo) {
        Map<Integer, Documento> resultado = new ChainHashMap<>();
        String prefijoNormalizado = normalizar(prefijo);

        NodoTrie nodo = raiz;
        for (int i = 0; i < prefijoNormalizado.length(); i++) {
            char c = prefijoNormalizado.charAt(i);
            nodo = nodo.getHijos().get(c);
            if (nodo == null) {
                return resultado; // no existe ningún camino con ese prefijo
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

    /**
     * DoublyLinkedList no expone un iterador público seguro (ver nota en
     * NodoTrie), así que se recorre con removeFirst()/addLast() en un ciclo
     * de tamaño fijo: cada elemento se retira y se reinserta de inmediato,
     * dejando la lista original intacta.
     */
    private void agregarListaAResultado(DoublyLinkedList<Documento> documentos, Map<Integer, Documento> resultado) {
        int total = documentos.size();
        for (int i = 0; i < total; i++) {
            Documento d = documentos.removeFirst();
            resultado.put(d.getId(), d);
            documentos.addLast(d);
        }
    }
}
