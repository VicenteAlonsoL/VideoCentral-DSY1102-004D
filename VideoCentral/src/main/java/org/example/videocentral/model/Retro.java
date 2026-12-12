package org.example.videocentral.model;

public class Retro extends Consola {
    public static final String TIPO = "Retro";

    private String formatoJuego;
    private boolean esOriginal;

    public Retro(String codigo, String marca, String modelo, int anioAdquisicion, boolean tieneGarantia, Cliente cliente, String formatoJuego, boolean esOriginal) {
        super(codigo, marca, modelo, anioAdquisicion, tieneGarantia, cliente);
        this.formatoJuego = validarFormatoJuego(formatoJuego);
        this.esOriginal = esOriginal;
    }

    private static String validarFormatoJuego(String formatoJuego) {
        if (!"Cartucho".equals(formatoJuego) && !"Disco".equals(formatoJuego)) {
            throw new IllegalArgumentException("El formato de juego debe ser Cartucho o Disco.");
        }
        return formatoJuego;
    }

    public String getFormatoJuego() {
        return formatoJuego;
    }

    public void setFormatoJuego(String formatoJuego) {
        this.formatoJuego = validarFormatoJuego(formatoJuego);
    }

    public boolean getEsOriginal() {
        return esOriginal;
    }

    public void setEsOriginal(boolean esOriginal) {
        this.esOriginal = esOriginal;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioPorHora() {
        if (esOriginal) {
            return PRECIO_BASE_POR_HORA + 2000;
        }
        return PRECIO_BASE_POR_HORA;
    }

    @Override
    public String mostrarInformacion() {
        if (esOriginal) {
            return formatoJuego + ", original";
        }
        return formatoJuego + ", no original";
    }
}
