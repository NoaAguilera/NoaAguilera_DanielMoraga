package org.example.rentagames.dao;

import org.example.rentagames.conexion.DatabaseConexion;
import org.example.rentagames.model.Arriendo;
import org.example.rentagames.model.Juego;
import org.example.rentagames.model.Socio;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ArriendoArchivoDAO implements ArriendoDAO {
    // el "uuuu" es el año normal fijo, el yyyy son los años d.c
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    @Override
    public List<Arriendo> obtenerTodosArriendos() {
        List<Arriendo> arriendos = new ArrayList<>();
        List<Socio> socios = new SocioArchivoDAO().obtenerTodosSocios();
        List<Juego> juegos = new JuegoArchivoDAO().obtenerTodosJuegos();
        String sql = "SELECT * FROM arriendo;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                Socio socio = null;
                for (Socio s : socios) {
                    if (s.getId() == rs.getInt("id_socio")) {
                        socio = s;
                    }
                }

                Juego juego = null;
                for (Juego j : juegos) {
                    if (j.getId() == rs.getInt("id_juego")) {
                        juego = j;
                    }
                }

                String fechaDevolucionReal = null;
                if (rs.getDate("fecha_devolucion_real") != null) {
                    fechaDevolucionReal = rs.getDate("fecha_devolucion_real").toLocalDate().format(FORMATO);
                }

                Arriendo arriendo = new Arriendo(rs.getInt("id"),
                        socio,
                        juego,
                        rs.getInt("dias"),
                        rs.getDate("fecha_inicio").toLocalDate().format(FORMATO),
                        fechaDevolucionReal);
                arriendos.add(arriendo);
            }
            return arriendos;
        } catch (SQLException e) {
            throw new ValidacionException("No se ha podido acceder a la base de datos.");
        }
    }

    @Override
    public void insertarArriendo(Arriendo arriendo) {
        String sql = "INSERT INTO arriendo(id_socio, id_juego, dias, fecha_inicio, fecha_devolucion_real) VALUES(?, ?, ?, ?, ?);";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setInt(1, arriendo.getSocio().getId());
            ps.setInt(2, arriendo.getJuego().getId());
            ps.setInt(3, arriendo.getDias());
            ps.setDate(4, Date.valueOf(LocalDate.parse(arriendo.getFechaInicio(), FORMATO)));
            if (arriendo.getFechaDevolucionReal() != null) {
                ps.setDate(5, Date.valueOf(LocalDate.parse(arriendo.getFechaDevolucionReal(), FORMATO)));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron insertar los datos.");
        }
    }

    @Override
    public void actualizarArriendo(Arriendo arriendo) {
        String sql = "UPDATE arriendo SET id_socio=?, id_juego=?, dias=?, fecha_inicio=?, fecha_devolucion_real=? WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setInt(1, arriendo.getSocio().getId());
            ps.setInt(2, arriendo.getJuego().getId());
            ps.setInt(3, arriendo.getDias());
            ps.setDate(4, Date.valueOf(LocalDate.parse(arriendo.getFechaInicio(), FORMATO)));
            if (arriendo.getFechaDevolucionReal() != null) {
                ps.setDate(5, Date.valueOf(LocalDate.parse(arriendo.getFechaDevolucionReal(), FORMATO)));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, arriendo.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron actualizar los datos.");
        }
    }

    @Override
    public void eliminarArriendo(int id) {
        String sql = "DELETE FROM arriendo WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo eliminar el arriendo.");
        }
    }
}