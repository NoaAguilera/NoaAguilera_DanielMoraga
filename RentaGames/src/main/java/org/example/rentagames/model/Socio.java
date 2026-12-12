package org.example.rentagames.model;


public class Socio {

    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;


    public Socio() {
    }

    public Socio(int id, String rut, String nombreCompleto, String telefono) {
        this.id = id;
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
