package org.example.rentagames.dao;


import org.example.rentagames.model.Arriendo;

import java.util.List;

public interface ArriendoDAO {
    List<Arriendo> obtenerTodosArriendos();


    void insertarArriendo(Arriendo arriendo);


    void actualizarArriendo(Arriendo Arriendo);


    void eliminarArriendo(int id);
}
