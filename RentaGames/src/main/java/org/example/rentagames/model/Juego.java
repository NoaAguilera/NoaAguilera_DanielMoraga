package org.example.rentagames.model;

public abstract class Juego implements Arrendable {
    public String ESTADO_DISPONIBLE = "Disponible";
    public String ESTADO_ARRENDADO = "Arrendado";
    public String ESTADO_DEVUELTO = "Devuelto";

    protected int id;
    protected String codigo;
    protected String titulo;
    protected String plataforma;
    protected int anioLanzamiento;
    protected String genero;
    protected String clasificacion;
    protected String estado;


    public Juego(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado) {
        this.id = id;
        this.codigo = codigo;
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.anioLanzamiento = anioLanzamiento;
        this.genero = genero;
        this.clasificacion = clasificacion;
        this.estado = ESTADO_DISPONIBLE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = plataforma;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }


    public void cambiarEstadoArrendado() {
        this.estado = ESTADO_ARRENDADO;
    }


    public void cambiarEstadoDevuelto() {
        this.estado = ESTADO_DEVUELTO;
    }

    @Override
    public double calcularTarifaDiaria() {
        return 0;
    }

    protected abstract String getTipo();

    @Override
    public String toString() {
        return "Código: " + codigo + " | Título: " + titulo + " | Estado: " + estado;
    }


}
