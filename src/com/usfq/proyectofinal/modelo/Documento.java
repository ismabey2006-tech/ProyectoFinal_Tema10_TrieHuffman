package com.usfq.proyectofinal.modelo;

import java.nio.charset.StandardCharsets;

/**
 * Entidad simple: identificador, nombre, contenido original intacto y
 * métricas de compresión. No realiza entrada/salida por consola.
 */
public class Documento {

    private final int id;
    private final String nombre;
    private final String contenido;
    private final long tamanioOriginalBytes;
    private long tamanioComprimidoBytes;
    private boolean comprimido;

    public Documento(int id, String nombre, String contenido) {
        this.id = id;
        this.nombre = nombre;
        this.contenido = contenido;
        this.tamanioOriginalBytes = contenido.getBytes(StandardCharsets.UTF_8).length;
        this.tamanioComprimidoBytes = -1;
        this.comprimido = false;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContenido() {
        return contenido;
    }

    public long getTamanioOriginalBytes() {
        return tamanioOriginalBytes;
    }

    public long getTamanioComprimidoBytes() {
        return tamanioComprimidoBytes;
    }

    public boolean isComprimido() {
        return comprimido;
    }

    public void registrarCompresion(long tamanioComprimidoBytes) {
        this.tamanioComprimidoBytes = tamanioComprimidoBytes;
        this.comprimido = true;
    }

    /** Porcentaje de ahorro respecto al tamaño original. Puede ser negativo. */
    public double getPorcentajeAhorro() {
        if (!comprimido || tamanioOriginalBytes == 0) {
            return 0.0;
        }
        return (1.0 - ((double) tamanioComprimidoBytes / (double) tamanioOriginalBytes)) * 100.0;
    }
}
