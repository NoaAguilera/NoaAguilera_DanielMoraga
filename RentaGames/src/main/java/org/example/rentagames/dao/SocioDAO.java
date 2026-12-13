package org.example.rentagames.dao;

import org.example.rentagames.model.Socio;

import java.util.List;

public interface SocioDAO {
    List<Socio> obtenerTodosSocios();

    void insertarSocio(Socio socio);

    void actualizarSocio(Socio socio);

    void eliminarSocio(int id);
}
