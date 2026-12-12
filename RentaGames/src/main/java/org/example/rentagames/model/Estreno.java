package org.example.rentagames.model;



public class Estreno extends Juego {

    private static final double TARIFA_BASE = 3500;
    private static final double RECARGO_DELUXE = 1000;

    private int semanasDesdeLanzamiento;
    private boolean deluxe;


    public Estreno(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
    }

    public Estreno(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, int semanasDesdeLanzamiento, boolean deluxe) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        this.semanasDesdeLanzamiento = semanasDesdeLanzamiento;
        this.deluxe = deluxe;
    }

    public int getSemanasDesdeLanzamiento() {
        return semanasDesdeLanzamiento;
    }

    public void setSemanasDesdeLanzamiento(int semanasDesdeLanzamiento) {
        this.semanasDesdeLanzamiento = semanasDesdeLanzamiento;
    }

    public boolean isDeluxe() {
        return deluxe;
    }

    public void setDeluxe(boolean deluxe) {
        this.deluxe = deluxe;
    }

    @Override
    public double calcularTarifaDiaria() {
        if (deluxe) {
            return TARIFA_BASE + RECARGO_DELUXE;
        }
        return TARIFA_BASE;
    }

    @Override
    public String getTipo() {
        return "Estreno";
    }
}
