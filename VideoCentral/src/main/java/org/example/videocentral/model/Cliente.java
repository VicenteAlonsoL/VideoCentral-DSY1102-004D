package org.example.videocentral.model;

public class Cliente {
    private final String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String correo, String telefono) {
        this.rut = validarRut(rut);
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
        this.correo = validarCorreo(correo);
        this.telefono = validarTelefono(telefono);
    }

    private static String validarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("Ingresa el RUT del cliente.");
        }
        return rut.trim();
    }

    private static String validarNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("Ingresa el nombre completo del cliente.");
        }
        return nombreCompleto.trim();
    }

    private static String validarCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Ingresa el correo del cliente.");
        }

        correo = correo.trim();
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Ingresa un correo con formato nombre@dominio.cl y sin espacios.");
        }
        return correo;
    }

    public static boolean soloDigitos(String texto) {
        return texto != null && texto.matches("[0-9]+");
    }

    private static String validarTelefono(String telefono) {
        if (!soloDigitos(telefono) || telefono.length() != 9) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return telefono;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = validarCorreo(correo);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = validarTelefono(telefono);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
