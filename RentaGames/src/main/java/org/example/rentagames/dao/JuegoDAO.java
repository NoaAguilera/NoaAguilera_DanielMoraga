package org.example.rentagames.dao;

import org.example.rentagames.model.Juego;

import java.util.List;

public interface JuegoDAO {

    List<Juego> obtenerTodosJuegos();


    void insertarJuego(Juego juego);


    void actualizarJuego(Juego juego);


    void eliminarJuego(int id);
}
