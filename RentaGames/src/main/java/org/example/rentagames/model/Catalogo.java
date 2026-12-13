package org.example.rentagames.model;

import org.example.rentagames.exception.ValidacionException;

//Juego de catálogo. Tarifa diaria: base $2.000; si la clasificación es +16 o +18, recargo de $500.

public class Catalogo extends Juego {

    private static final double TARIFA_BASE = 2000;
    private static final double RECARGO_CLASIFICACION = 500;
    private static final String CLASIFICACION_16 = "+16";
    private static final String CLASIFICACION_18 = "+18";
    private static final int MIN_JUGADORES = 1;
    private static final int MAX_JUGADORES = 8;

    private boolean incluyeManual;
    private int maxJugadores;

    public Catalogo(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, boolean incluyeManual, int maxJugadores) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        setIncluyeManual(incluyeManual);
        setMaxJugadores(maxJugadores);
    }

    public boolean isIncluyeManual() {
        return incluyeManual;
    }

    public void setIncluyeManual(boolean incluyeManual) {
        this.incluyeManual = incluyeManual;
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public void setMaxJugadores(int maxJugadores) {
        if (maxJugadores < MIN_JUGADORES || maxJugadores > MAX_JUGADORES) {
            throw new ValidacionException("El máximo de jugadores debe estar entre " + MIN_JUGADORES + " y " + MAX_JUGADORES + ".");
        }
        this.maxJugadores = maxJugadores;
    }

    @Override
    public double calcularTarifaDiaria() {
        if (CLASIFICACION_16.equals(getClasificacion()) || CLASIFICACION_18.equals(getClasificacion())) {
            return TARIFA_BASE + RECARGO_CLASIFICACION;
        }
        return TARIFA_BASE;
    }

    @Override
    public String getTipo() {
        return "Catálogo";
    }
}
