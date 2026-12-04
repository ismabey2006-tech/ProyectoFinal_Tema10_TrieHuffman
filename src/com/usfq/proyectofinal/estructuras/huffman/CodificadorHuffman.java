package com.usfq.proyectofinal.estructuras.huffman;

import TDA.ChainHashMap;
import TDA.HeapPriorityQueue;
import TDA.Map;
import TDA.PriorityQueue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class CodificadorHuffman {

    public Map<Character, Integer> contarFrecuencias(String contenido) {
        Map<Character, Integer> frecuencias = new ChainHashMap<>();
        for (int i = 0; i < contenido.length(); i++) {
            char c = contenido.charAt(i);
            Integer actual = frecuencias.get(c);
            frecuencias.put(c, (actual == null) ? 1 : actual + 1);
        }
        return frecuencias;
    }

    public NodoHuffman construirArbol(Map<Character, Integer> frecuencias) {
        Character[] simbolos = new Character[frecuencias.size()];
        int i = 0;
        for (Character simbolo : frecuencias.keySet()) {
            simbolos[i++] = simbolo;
        }
        ordenarPorCodigoDeCaracter(simbolos);

        PriorityQueue<NodoHuffman, NodoHuffman> cola = new HeapPriorityQueue<>();
        for (Character simbolo : simbolos) {
            NodoHuffman hoja = new NodoHuffman(simbolo, frecuencias.get(simbolo));
            cola.insert(hoja, hoja);
        }
        if (cola.isEmpty()) {
            return null;
        }
        while (cola.size() > 1) {
            NodoHuffman izquierdo = cola.removeMin().getKey();
            NodoHuffman derecho = cola.removeMin().getKey();
            NodoHuffman padre = new NodoHuffman(izquierdo.getFrecuencia() + derecho.getFrecuencia(), izquierdo, derecho);
            cola.insert(padre, padre);
        }
        return cola.removeMin().getKey();
    }

    private void ordenarPorCodigoDeCaracter(Character[] simbolos) {
        for (int i = 1; i < simbolos.length; i++) {
            char actual = simbolos[i];
            int j = i - 1;
            while (j >= 0 && simbolos[j] > actual) {
                simbolos[j + 1] = simbolos[j];
                j--;
            }
            simbolos[j + 1] = actual;
        }
    }

    public Map<Character, String> generarCodigos(NodoHuffman raiz) {
        Map<Character, String> codigos = new ChainHashMap<>();
        if (raiz == null) {
            return codigos;
        }
        if (raiz.esHoja()) {
            codigos.put(raiz.getSimbolo(), "0");
            return codigos;
        }
        generarCodigosRecursivo(raiz, new StringBuilder(), codigos);
        return codigos;
    }

    private void generarCodigosRecursivo(NodoHuffman nodo, StringBuilder prefijo, Map<Character, String> codigos) {
        if (nodo.esHoja()) {
            codigos.put(nodo.getSimbolo(), prefijo.toString());
            return;
        }
        prefijo.append('0');
        generarCodigosRecursivo(nodo.getIzquierdo(), prefijo, codigos);
        prefijo.deleteCharAt(prefijo.length() - 1);

        prefijo.append('1');
        generarCodigosRecursivo(nodo.getDerecho(), prefijo, codigos);
        prefijo.deleteCharAt(prefijo.length() - 1);
    }

    public byte[] comprimir(String contenido) {
        try {
            Map<Character, Integer> frecuencias = contarFrecuencias(contenido);
            NodoHuffman raiz = construirArbol(frecuencias);
            Map<Character, String> codigos = generarCodigos(raiz);

            StringBuilder bits = new StringBuilder();
            for (int i = 0; i < contenido.length(); i++) {
                bits.append(codigos.get(contenido.charAt(i)));
            }

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream salida = new DataOutputStream(buffer);

            salida.writeInt(frecuencias.size());
            for (Character simbolo : frecuencias.keySet()) {
                salida.writeChar(simbolo);
                salida.writeInt(frecuencias.get(simbolo));
            }
            salida.writeInt(bits.length());
            empaquetarBits(bits.toString(), salida);

            salida.flush();
            return buffer.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo comprimir el contenido", e);
        }
    }

    public String descomprimir(byte[] datosComprimidos) {
        try {
            DataInputStream entrada = new DataInputStream(new ByteArrayInputStream(datosComprimidos));

            int numSimbolos = entrada.readInt();
            Map<Character, Integer> frecuencias = new ChainHashMap<>();
            for (int i = 0; i < numSimbolos; i++) {
                char simbolo = entrada.readChar();
                int frecuencia = entrada.readInt();
                frecuencias.put(simbolo, frecuencia);
            }

            int totalBits = entrada.readInt();
            String bits = desempaquetarBits(entrada, totalBits);

            if (totalBits == 0) {
                return "";
            }

            NodoHuffman raiz = construirArbol(frecuencias);
            if (raiz.esHoja()) {
                StringBuilder resultado = new StringBuilder(bits.length());
                for (int i = 0; i < bits.length(); i++) {
                    resultado.append(raiz.getSimbolo());
                }
                return resultado.toString();
            }

            StringBuilder resultado = new StringBuilder();
            NodoHuffman actual = raiz;
            for (int i = 0; i < bits.length(); i++) {
                actual = (bits.charAt(i) == '0') ? actual.getIzquierdo() : actual.getDerecho();
                if (actual.esHoja()) {
                    resultado.append(actual.getSimbolo());
                    actual = raiz;
                }
            }
            return resultado.toString();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo descomprimir el contenido", e);
        }
    }

    private void empaquetarBits(String bits, DataOutputStream salida) throws IOException {
        int totalBytes = (bits.length() + 7) / 8;
        for (int i = 0; i < totalBytes; i++) {
            int b = 0;
            for (int j = 0; j < 8; j++) {
                int indice = i * 8 + j;
                int bit = (indice < bits.length() && bits.charAt(indice) == '1') ? 1 : 0;
                b = (b << 1) | bit;
            }
            salida.writeByte(b);
        }
    }

    private String desempaquetarBits(DataInputStream entrada, int totalBits) throws IOException {
        StringBuilder bits = new StringBuilder(totalBits);
        int totalBytes = (totalBits + 7) / 8;
        for (int i = 0; i < totalBytes; i++) {
            int b = entrada.readByte() & 0xFF;
            for (int j = 7; j >= 0 && bits.length() < totalBits; j--) {
                bits.append(((b >> j) & 1) == 1 ? '1' : '0');
            }
        }
        return bits.toString();
    }
}
