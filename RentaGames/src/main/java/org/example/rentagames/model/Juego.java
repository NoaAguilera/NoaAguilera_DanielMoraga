package org.example.rentagames.model;

import org.example.rentagames.dao.ValidacionException;

import java.util.List;

public abstract class Juego implements Arrendable {
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String ESTADO_DEVUELTO = "Devuelto";

    // Listas con las plataformas, generos y clasificaciones
    public static final List<String> ESTADOS = List.of(ESTADO_DISPONIBLE, ESTADO_ARRENDADO, ESTADO_DEVUELTO);
    public static final List<String> PLATAFORMAS = List.of(
            "PlayStation", "PlayStation 2", "PlayStation 3", "PlayStation 4", "PlayStation 5",
            "Xbox", "Xbox 360", "Xbox One", "Xbox Series",
            "GameCube", "Wii", "Wii U", "PC");
    public static final List<String> GENEROS = List.of(
            "Acción", "Aventura", "Carreras", "Deportes", "Estrategia", "Lucha",
            "Plataformas", "RPG", "Shooter", "Simulación", "Terror");
    // Clasificaciones basados en el estandar PEGI en Europa
    public static final List<String> CLASIFICACIONES = List.of("+3", "+7", "+12", "+16", "+18");


    protected int id;
    protected String codigo;
    protected String titulo;
    protected String plataforma;
    protected int anioLanzamiento;
    protected String genero;
    protected String clasificacion;
    protected String estado;


    public Juego(int id, String codigo, String titulo, String plataforma, int anioLanzamiento, String genero, String clasificacion, String estado) {
        setId(id);
        setCodigo(codigo);
        setTitulo(titulo);
        setPlataforma(plataforma);
        setAnioLanzamiento(anioLanzamiento);
        setGenero(genero);
        setClasificacion(clasificacion);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El id del juego no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El código del juego es obligatorio.");
        }
        codigo = codigo.trim().toUpperCase();
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ValidacionException("El título del juego es obligatorio.");
        }
        titulo = titulo.trim();
        if (titulo.length() > 60) {
            throw new ValidacionException("El título no puede superar los 60 caracteres.");
        }
        this.titulo = titulo;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        this.plataforma = validarOpcion(plataforma, PLATAFORMAS, "plataforma");
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {;
        if (anioLanzamiento < 1990 || anioLanzamiento > 2026) {
            throw new ValidacionException("El año de lanzamiento debe estar entre 1990 y 2026.");
        }
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = validarOpcion(genero, GENEROS, "género");
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = validarOpcion(clasificacion, CLASIFICACIONES, "clasificación");
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = validarOpcion(estado, ESTADOS, "estado");
    }


    public void cambiarEstadoArrendado() {
        this.estado = ESTADO_ARRENDADO;
    }


    public void cambiarEstadoDevuelto() {
        this.estado = ESTADO_DEVUELTO;
    }

    protected abstract String getTipo();

    // Revisa que el valor no esté vacío y que sea una de las opciones permitidas
    protected static String validarOpcion(String valor, List<String> opciones, String nombreCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo " + nombreCampo + " es obligatorio.");
        }
        valor = valor.trim();
        if (!opciones.contains(valor)) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser una de estas opciones: " + String.join(", ", opciones) + ".");
        }
        return valor;
    }

    @Override
    public String toString() {
        return "Código: " + codigo + " | Título: " + titulo + " | Estado: " + estado;
    }


}
