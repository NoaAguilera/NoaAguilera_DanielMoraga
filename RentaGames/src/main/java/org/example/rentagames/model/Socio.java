package org.example.rentagames.model;

import org.example.rentagames.dao.ValidacionException;

public class Socio {

    // RUT con puntos y guion, por ejemplo 11.111.111-1 (12 caracteres)
    private static final int LARGO_RUT = 12;
    private static final int LARGO_MINIMO_NOMBRE = 3;
    private static final int LARGO_MAXIMO_NOMBRE = 60;



    private int id;
    private String rut;
    private String nombreCompleto;
    private long telefono;


    public Socio() {
    }

    public Socio(int id, String rut, String nombreCompleto, long telefono) {
        setId(id);
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El id del socio no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del socio es obligatorio.");
        }
        rut = rut.trim();
        if (rut.length() < 11 || rut.length() > 12) {
            throw new ValidacionException("El RUT debe tener entre 11 y 12 caracteres, con puntos y guion (ejemplo: 11.111.111-1).");
        }
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo es obligatorio.");
        }
        nombreCompleto = nombreCompleto.trim();
        if (nombreCompleto.length() < 3 || nombreCompleto.length() > 60) {
            throw new ValidacionException("El nombre completo debe tener entre 3 y 60 caracteres.");
        }
        this.nombreCompleto = nombreCompleto;
    }

    public long getTelefono() {
        return telefono;
    }

    public void setTelefono(long telefono) {
        // La L se agrega al final para que lo interprete como un valor Long en vez de Int
        if (telefono < 56900000000L || telefono > 56999999999L) {
            throw new ValidacionException("El teléfono debe tener 11 dígitos (ejemplo: 56912341234).");
        }
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
