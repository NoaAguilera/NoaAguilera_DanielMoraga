package org.example.rentagames.model;

import org.example.rentagames.dao.ValidacionException;

//Tarifa diaria: base $3.500; si es edición deluxe, recargo de $1.000.

public class Estreno extends Juego {

    private static final double TARIFA_BASE = 3500;
    private static final double RECARGO_DELUXE = 1000;
    private static final int MAX_SEMANAS = 12;

    private int semanasDesdeLanzamiento;
    private boolean deluxe;


    public Estreno(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, int semanasDesdeLanzamiento, boolean deluxe) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        setSemanasDesdeLanzamiento(semanasDesdeLanzamiento);
        setDeluxe(deluxe);
    }

    public int getSemanasDesdeLanzamiento() {
        return semanasDesdeLanzamiento;
    }

    public void setSemanasDesdeLanzamiento(int semanasDesdeLanzamiento) {
        if (semanasDesdeLanzamiento < 0 || semanasDesdeLanzamiento > 12) {
            throw new ValidacionException("Las semanas desde el lanzamiento deben estar entre 0 y 12"
                    + ". Si pasaron más de 12 semanas, el juego debe pasar a Catálogo.");
        }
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
