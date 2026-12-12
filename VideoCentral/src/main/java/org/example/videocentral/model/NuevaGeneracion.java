package org.example.videocentral.model;

public class NuevaGeneracion extends Consola{
    public static final String TIPO = "Nueva Generación";

    private int capacidadAlmacenamiento;
    private boolean conAccesorios;

    public NuevaGeneracion(String codigo, String marca, String modelo, int anioAdquisicion, boolean tieneGarantia, Cliente cliente, boolean conAccesorios, int capacidadAlmacenamiento) {
        super(codigo, marca, modelo, anioAdquisicion, tieneGarantia, cliente);
        this.capacidadAlmacenamiento = validarCapacidadAlmacenamiento(capacidadAlmacenamiento);
        this.conAccesorios = conAccesorios;
    }

    private static int validarCapacidadAlmacenamiento(int capacidadAlmacenamiento) {
        if (capacidadAlmacenamiento < 512 || capacidadAlmacenamiento > 2000) {
            throw new IllegalArgumentException("La capacidad debe estar entre 512 y 2000 GB.");
        }
        return capacidadAlmacenamiento;
    }

    public int getCapacidadAlmacenamiento() {
        return capacidadAlmacenamiento;
    }

    public void setCapacidadAlmacenamiento(int capacidadAlmacenamiento) {
        this.capacidadAlmacenamiento = validarCapacidadAlmacenamiento(capacidadAlmacenamiento);
    }

    public boolean getConAccesorios() {
        return conAccesorios;
    }

    public void setConAccesorios(boolean conAccesorios) {
        this.conAccesorios = conAccesorios;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularPrecioPorHora() {
        if (conAccesorios) {
            return PRECIO_BASE_POR_HORA + 4000;
        }
        return PRECIO_BASE_POR_HORA;
    }

    @Override
    public String mostrarInformacion() {
        if (conAccesorios) {
            return capacidadAlmacenamiento + " GB, con accesorios";
        }
        return capacidadAlmacenamiento + " GB, sin accesorios";
    }

}
