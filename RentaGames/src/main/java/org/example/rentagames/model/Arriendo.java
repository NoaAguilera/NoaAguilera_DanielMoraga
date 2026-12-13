package org.example.rentagames.model;

import org.example.rentagames.exception.ValidacionException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;


//El costo es la tarifa diaria por la cantidad de días; la multa es el 50% de la tarifa diaria por cada día de atraso.

public class Arriendo {

    private static final double PORCENTAJE_MULTA = 0.50;
    // STRICT para que fechas como 31-02-2026 no se acepten
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final int MIN_DIAS = 1;
    private static final int MAX_DIAS = 30;

    private int id;
    private Socio socio;
    private Juego juego;
    private int dias;
    private String fechaInicio;
    private String fechaDevolucionReal;


    public Arriendo() {
    }

    public Arriendo(int id, Socio socio, Juego juego, int dias, String fechaInicio, String fechaDevolucionReal) {
        setId(id);
        setSocio(socio);
        setJuego(juego);
        setDias(dias);
        setFechaInicio(fechaInicio);
        setFechaDevolucionReal(fechaDevolucionReal);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El id del arriendo no puede ser negativo.");
        }
        this.id = id;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new ValidacionException("Debe seleccionar un socio.");
        }
        this.socio = socio;
    }

    public Juego getJuego() {
        return juego;
    }

    public void setJuego(Juego juego) {
        if (juego == null) {
            throw new ValidacionException("Debe seleccionar un juego.");
        }
        this.juego = juego;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        if (dias < MIN_DIAS || dias > MAX_DIAS) {
            throw new ValidacionException("Los días de arriendo deben estar entre " + MIN_DIAS + " y " + MAX_DIAS + ".");
        }
        this.dias = dias;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        if (fechaInicio == null || fechaInicio.trim().isEmpty()) {
            throw new ValidacionException("La fecha de inicio es obligatoria.");
        }
        fechaInicio = fechaInicio.trim();
        parsearFecha(fechaInicio, "fecha de inicio");
        this.fechaInicio = fechaInicio;
    }

    public String getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    // La devolución real es opcional: vacía o null significa que el juego aún no se devuelve
    public void setFechaDevolucionReal(String fechaDevolucionReal) {
        if (fechaDevolucionReal == null || fechaDevolucionReal.trim().isEmpty()) {
            this.fechaDevolucionReal = null;
            return;
        }
        fechaDevolucionReal = fechaDevolucionReal.trim();
        LocalDate real = parsearFecha(fechaDevolucionReal, "fecha de devolución real");
        if (fechaInicio != null && real.isBefore(LocalDate.parse(fechaInicio, FORMATO))) {
            throw new ValidacionException("La fecha de devolución real no puede ser anterior a la fecha de inicio.");
        }
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    // Convierte el texto a fecha o avisa qué hay que corregir
    private static LocalDate parsearFecha(String texto, String nombreCampo) {
        try {
            return LocalDate.parse(texto, FORMATO);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("La " + nombreCampo + " debe ser una fecha válida con el formato dd-MM-aaaa (por ejemplo 05-12-2026).");
        }
    }


    // El metodo recibe la fecha en String y lo convierte a fecha con el formato, suma los dias
    // a tardar para la devolucion prevista y listo
    public String getFechaDevolucionPrevista() {
        return calcularFechaPrevista().format(FORMATO);
    }

    private LocalDate calcularFechaPrevista() {
        return LocalDate.parse(fechaInicio, FORMATO).plusDays(dias);
    }


    public double calcularCosto() {
        return juego.calcularTarifaDiaria() * dias;
    }


    public int calcularDiasAtraso() {
        if (fechaDevolucionReal == null || fechaDevolucionReal.trim().isEmpty()) {
            return 0;
        }
        LocalDate prevista = calcularFechaPrevista();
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
