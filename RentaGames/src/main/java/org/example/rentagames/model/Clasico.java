package org.example.rentagames.model;

import org.example.rentagames.dao.ValidacionException;

import java.util.List;

//Tarifa diaria: base $1.500; si tiene más de 25 años de antigüedad, recargo de $500.

public class Clasico extends Juego {

    public static final List<String> REGIONES = List.of("NTSC", "PAL", "NTSC-J");

    private static final double TARIFA_BASE = 1500;
    private static final double RECARGO_ANTIGUEDAD = 500;
    private static final int LIMITE_ANTIGUEDAD = 25;
    private static final int MAX_ANIOS_ANTIGUEDAD = 50;

    private int aniosAntiguedad;
    private String region;

    public Clasico(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado, int aniosAntiguedad, String region) {
        super(id, codigo, titulo, plataforma, anioLanzamiento, genero, clasificacion, estado);
        setAniosAntiguedad(aniosAntiguedad);
        setRegion(region);
    }

    public int getAniosAntiguedad() {
        return aniosAntiguedad;
    }

    public void setAniosAntiguedad(int aniosAntiguedad) {
        if (aniosAntiguedad < 0 || aniosAntiguedad > MAX_ANIOS_ANTIGUEDAD) {
            throw new ValidacionException("Los años de antigüedad deben estar entre 0 y 50.");
        }
        this.aniosAntiguedad = aniosAntiguedad;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = validarOpcion(region, REGIONES, "región");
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
