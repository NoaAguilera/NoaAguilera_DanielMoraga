package org.example.rentagames.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


//El costo es la tarifa diaria por la cantidad de días; la multa es el 50% de la tarifa diaria por cada día de atraso.

public class Arriendo {

    private static final double PORCENTAJE_MULTA = 0.50;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private int id;
    private Socio socio;
    private Juego juego;
    private int dias;
    private String fechaInicio;
    private String fechaDevolucionReal;


    public Arriendo() {
    }

    public Arriendo(int id, Socio socio, Juego juego, int dias, String fechaInicio, String fechaDevolucionReal) {
        this.id = id;
        this.socio = socio;
        this.juego = juego;
        this.dias = dias;
        this.fechaInicio = fechaInicio;
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public Juego getJuego() {
        return juego;
    }

    public void setJuego(Juego juego) {
        this.juego = juego;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = dias;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(String fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }


    // El metodo recibe la fecha en String y lo convierte a fecha con el formato, suma los dias
    // a tardar para la devolucion prevista y listo
    public String getFechaDevolucionPrevista() {
        return LocalDate.parse(fechaInicio, FORMATO).plusDays(dias).format(FORMATO);
    }


    public double calcularCosto() {
        return juego.calcularTarifaDiaria() * dias;
    }


    public int calcularDiasAtraso() {
        if (fechaDevolucionReal == null || fechaDevolucionReal.trim().isEmpty()) {
            return 0;
        }
        LocalDate prevista = LocalDate.parse(getFechaDevolucionPrevista(), FORMATO);
        LocalDate real = LocalDate.parse(fechaDevolucionReal, FORMATO);
        int atraso = (int) ChronoUnit.DAYS.between(prevista, real);
        if (atraso > 0) {
            return atraso;
        }
        return 0;
    }


    public double calcularMulta() {
        return juego.calcularTarifaDiaria() * PORCENTAJE_MULTA * calcularDiasAtraso();
    }

    @Override
    public String toString() {
        return "Socio: " + socio + " | Juego: " + juego + " | Días: " + dias;
    }
}
