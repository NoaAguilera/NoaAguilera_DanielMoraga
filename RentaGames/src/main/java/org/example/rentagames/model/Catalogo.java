package org.example.rentagames.model;



//Juego de catálogo. Tarifa diaria: base $2.000; si la clasificación es +16 o +18, recargo de $500.

public class Catalogo extends Juego {

    private static final double TARIFA_BASE = 2000;
    private static final double RECARGO_CLASIFICACION = 500;

    private boolean incluyeManual;
    private int maxJugadores;


    public Catalogo(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, boolean incluyeManual, int maxJugadores) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        this.incluyeManual = incluyeManual;
        this.maxJugadores = maxJugadores;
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
        this.maxJugadores = maxJugadores;
    }

    @Override
    public double calcularTarifaDiaria() {
        if ("+16".equals(getClasificacion()) || "+18".equals(getClasificacion())) {
            return TARIFA_BASE + RECARGO_CLASIFICACION;
        }
        return TARIFA_BASE;
    }

    @Override
    public String getTipo() {
        return "Catálogo";
    }
}
