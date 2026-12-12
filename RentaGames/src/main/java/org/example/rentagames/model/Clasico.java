package org.example.rentagames.model;


//Tarifa diaria: base $1.500; si tiene más de 25 años de antigüedad, recargo de $500.

public class Clasico extends Juego {

    private static final double TARIFA_BASE = 1500;
    private static final double RECARGO_ANTIGUEDAD = 500;
    private static final int LIMITE_ANTIGUEDAD = 25;

    private int aniosAntiguedad;
    private String region;

    public Clasico(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
    }

    public Clasico(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, int aniosAntiguedad, String region) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        this.aniosAntiguedad = aniosAntiguedad;
        this.region = region;
    }

    public int getAniosAntiguedad() {
        return aniosAntiguedad;
    }

    public void setAniosAntiguedad(int aniosAntiguedad) {
        this.aniosAntiguedad = aniosAntiguedad;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    @Override
    public double calcularTarifaDiaria() {
        if (aniosAntiguedad > LIMITE_ANTIGUEDAD) {
            return TARIFA_BASE + RECARGO_ANTIGUEDAD;
        }
        return TARIFA_BASE;
    }

    @Override
    public String getTipo() {
        return "Clásico";
    }
}
