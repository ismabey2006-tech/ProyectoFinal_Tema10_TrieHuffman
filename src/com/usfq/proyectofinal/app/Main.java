package com.usfq.proyectofinal.app;

import TDA.DoublyLinkedList;
import TDA.Map;
import com.usfq.proyectofinal.estructuras.huffman.CodificadorHuffman;
import com.usfq.proyectofinal.estructuras.trie.TrieDocumentos;
import com.usfq.proyectofinal.modelo.Documento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Scanner;

/**
 * Menú de consola: toda la interacción con el usuario y el manejo de
 * archivos vive aquí. Las entidades, el Trie y el codificador no imprimen
 * ni leen por consola.
 */
public class Main {

    private final Scanner sc = new Scanner(System.in);
    private final TrieDocumentos trie = new TrieDocumentos();
    private final CodificadorHuffman huffman = new CodificadorHuffman();
    private final DoublyLinkedList<Documento> documentos = new DoublyLinkedList<>();
    private int siguienteId = 1;

    public static void main(String[] args) {
        new Main().ejecutar();
    }

    private void ejecutar() {
        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String opcion = sc.nextLine().trim();
            switch (opcion) {
                case "1": cargarDocumento(); break;
                case "2": listarDocumentos(); break;
                case "3": buscarPorPrefijo(); break;
                case "4": comprimirDocumento(); break;
                case "5": descomprimirArchivo(); break;
                case "6": mostrarMetricas(); break;
                case "7": salir = true; break;
                default: System.out.println("Opción no válida.");
            }
        }
        System.out.println("Hasta luego.");
        sc.close();
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("===== Trie + Huffman - USFQ =====");
        System.out.println("1. Cargar un documento de texto");
        System.out.println("2. Listar los documentos cargados");
        System.out.println("3. Buscar documentos por prefijo de una palabra");
        System.out.println("4. Comprimir un documento");
        System.out.println("5. Descomprimir un archivo y guardar el contenido recuperado");
        System.out.println("6. Mostrar las métricas de compresión");
        System.out.println("7. Salir");
        System.out.print("Elija una opción: ");
    }

    private void cargarDocumento() {
        System.out.print("Ruta del archivo .txt a cargar: ");
        String ruta = sc.nextLine().trim();
        try {
            Path rutaArchivo = Paths.get(ruta);
            byte[] bytes = Files.readAllBytes(rutaArchivo);
            String contenido = new String(bytes, StandardCharsets.UTF_8);

            Documento documento = new Documento(siguienteId++, rutaArchivo.getFileName().toString(), contenido);
            documentos.addLast(documento);
            trie.indexarDocumento(documento);

            System.out.println("Documento cargado con id " + documento.getId()
                    + " (" + documento.getTamanioOriginalBytes() + " bytes).");
        } catch (IOException e) {
            System.out.println("No se pudo leer el archivo: " + e.getMessage());
        }
    }

    private void listarDocumentos() {
        if (documentos.isEmpty()) {
            System.out.println("No hay documentos cargados.");
            return;
        }
        System.out.println("Documentos cargados:");
        int total = documentos.size();
        for (int i = 0; i < total; i++) {
            Documento d = documentos.removeFirst();
            System.out.println("  [" + d.getId() + "] " + d.getNombre()
                    + " - " + d.getTamanioOriginalBytes() + " bytes"
                    + (d.isComprimido() ? " (comprimido)" : ""));
            documentos.addLast(d);
        }
    }

    private void buscarPorPrefijo() {
        System.out.print("Prefijo a buscar: ");
        String prefijo = sc.nextLine().trim();
        if (prefijo.isEmpty()) {
            System.out.println("Debe ingresar un prefijo.");
            return;
        }
        Map<Integer, Documento> resultado = trie.buscarPorPrefijo(prefijo);
        if (resultado.isEmpty()) {
            System.out.println("No se encontraron documentos con palabras que empiecen por \"" + prefijo + "\".");
            return;
        }
        System.out.println("Documentos encontrados:");
        for (Documento d : resultado.values()) {
            System.out.println("  [" + d.getId() + "] " + d.getNombre());
        }
    }

    private void comprimirDocumento() {
        Documento documento = pedirDocumentoPorId("Id del documento a comprimir: ");
        if (documento == null) {
            return;
        }
        System.out.print("Ruta de salida para el archivo comprimido (.huff): ");
        String rutaSalida = sc.nextLine().trim();
        try {
            byte[] datosComprimidos = huffman.comprimir(documento.getContenido());
            Files.write(Paths.get(rutaSalida), datosComprimidos);
            documento.registrarCompresion(datosComprimidos.length);

            System.out.printf(Locale.ROOT,
                    "Comprimido en \"%s\". Tamaño original: %d bytes. Tamaño comprimido (con metadatos): %d bytes. Ahorro: %.2f%%%n",
                    rutaSalida, documento.getTamanioOriginalBytes(), documento.getTamanioComprimidoBytes(),
                    documento.getPorcentajeAhorro());
            if (documento.getPorcentajeAhorro() < 0) {
                System.out.println("Nota: para documentos pequeños, el archivo comprimido puede resultar más grande que el original.");
            }
        } catch (IOException e) {
            System.out.println("No se pudo escribir el archivo comprimido: " + e.getMessage());
        }
    }

    private void descomprimirArchivo() {
        System.out.print("Ruta del archivo comprimido (.huff) a descomprimir: ");
        String rutaEntrada = sc.nextLine().trim();
        System.out.print("Ruta de salida para el contenido recuperado (.txt): ");
        String rutaSalida = sc.nextLine().trim();
        try {
            byte[] datosComprimidos = Files.readAllBytes(Paths.get(rutaEntrada));
            String contenidoRecuperado = huffman.descomprimir(datosComprimidos);
            Files.write(Paths.get(rutaSalida), contenidoRecuperado.getBytes(StandardCharsets.UTF_8));
            System.out.println("Contenido recuperado guardado en \"" + rutaSalida + "\".");
        } catch (IOException e) {
            System.out.println("No se pudo descomprimir el archivo: " + e.getMessage());
        }
    }

    private void mostrarMetricas() {
        if (documentos.isEmpty()) {
            System.out.println("No hay documentos cargados.");
            return;
        }
        boolean algunoComprimido = false;
        int total = documentos.size();
        for (int i = 0; i < total; i++) {
            Documento d = documentos.removeFirst();
            if (d.isComprimido()) {
                algunoComprimido = true;
                System.out.printf(Locale.ROOT,
                        "[%d] %s -> original: %d bytes, comprimido: %d bytes, ahorro: %.2f%%%n",
                        d.getId(), d.getNombre(), d.getTamanioOriginalBytes(),
                        d.getTamanioComprimidoBytes(), d.getPorcentajeAhorro());
            }
            documentos.addLast(d);
        }
        if (!algunoComprimido) {
            System.out.println("Todavía no se ha comprimido ningún documento.");
        }
    }

    private Documento pedirDocumentoPorId(String mensaje) {
        System.out.print(mensaje);
        String texto = sc.nextLine().trim();
        int id;
        try {
            id = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("Id no válido.");
            return null;
        }

        int total = documentos.size();
        Documento encontrado = null;
        for (int i = 0; i < total; i++) {
            Documento d = documentos.removeFirst();
            if (d.getId() == id && encontrado == null) {
                encontrado = d;
            }
            documentos.addLast(d);
        }
        if (encontrado == null) {
            System.out.println("No existe un documento cargado con id " + id + ".");
        }
        return encontrado;
    }
}
