package org.example.videocentral.model;

import java.util.List;

public abstract class Consola implements DescripcionConsola {

    public static final List<String> ESTADOS = List.of("Registrada", "Arrendada", "Devuelta", "Finalizada");
    protected static final int PRECIO_BASE_POR_HORA = 6000;
    private final String codigo;
    private String marca;
    private String modelo;
    private int anioAdquisicion;
    private boolean tieneGarantia;
    private final Cliente cliente;
    private String estado = "Registrada";

    protected Consola(String codigo, String marca, String modelo, int anioAdquisicion, boolean tieneGarantia, Cliente cliente) {
        this.codigo = validarCodigo(codigo);
        this.marca = validarTexto(marca, "la marca");
        this.modelo = validarTexto(modelo, "el modelo");
        this.anioAdquisicion = validarAnio(anioAdquisicion);
        this.tieneGarantia = tieneGarantia;
        this.cliente = cliente;
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank() || codigo.length() < 6 || codigo.length() > 7) {
            throw new IllegalArgumentException("Ingresa un código como RET-001.");
        }
        return codigo;
    }

    private static String validarTexto(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Ingresa " + campo + " de la consola.");
        }
        return texto.trim();
    }

    private static int validarAnio(int anioAdquisicion) {
        if (anioAdquisicion < 2015 || anioAdquisicion > 2026) {
            throw new IllegalArgumentException("El año de adquisición debe estar entre 2015 y 2026.");
        }
        return anioAdquisicion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = validarTexto(marca, "la marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = validarTexto(modelo, "el modelo");
    }

    public int getAnioAdquisicion() {
        return anioAdquisicion;
    }

    public void setAnioAdquisicion(int anioAdquisicion) {
        this.anioAdquisicion = validarAnio(anioAdquisicion);
    }

    public boolean getTieneGarantia() {
        return tieneGarantia;
    }

    public void setTieneGarantia(boolean tieneGarantia) {
        this.tieneGarantia = tieneGarantia;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void validarCliente() {
        if ("Arrendada".equals(estado) && cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente registrado para arrendar la consola.");
        }
        if (!"Arrendada".equals(estado) && cliente != null) {
            throw new IllegalArgumentException("Solo una consola arrendada puede tener un cliente.");
        }
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        validarEstado(estado);
        this.estado = estado;
    }

    public static void validarEstado(String estado) {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Elige Registrada, Arrendada, Devuelta o Finalizada.");
        }
    }

    public abstract String getTipo();

    public abstract int calcularPrecioPorHora();

    @Override
    public String toString() {
        return "Consola{" +
                "codigo='" + codigo + '\'' +
                ", marca='" + marca + '\'' +
                ", modelo='" + modelo + '\'' +
                ", anioAdquisicion=" + anioAdquisicion +
                ", tieneGarantia=" + tieneGarantia +
                ", cliente=" + cliente +
                ", estado='" + estado + '\'' +
                mostrarInformacion()+
                '}';
    }
}
