package org.example.rentagames.dao;

import org.example.rentagames.conexion.DatabaseConexion;
import org.example.rentagames.model.Catalogo;
import org.example.rentagames.model.Clasico;
import org.example.rentagames.model.Estreno;
import org.example.rentagames.model.Juego;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JuegoArchivoDAO implements JuegoDAO {


    @Override
    public List<Juego> obtenerTodosJuegos() {
        List<Juego> juegos = new ArrayList<>();
        String sql = "SELECT * FROM juego;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {

                if (rs.getInt("id_tipo") == 1) {
                    Estreno estreno = new Estreno(rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("titulo"),
                            rs.getString("plataforma"),
                            rs.getInt("anio_lanzamiento"),
                            rs.getString("genero"),
                            rs.getString("clasificacion"),
                            rs.getString("estado"),
                            rs.getInt("semanas_desde_lanzamiento"),
                            rs.getBoolean("es_deluxe"));
                    juegos.add(estreno);
                } else if (rs.getInt("id_tipo") == 2) {
                    Catalogo catalogo = new Catalogo(rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("titulo"),
                            rs.getString("plataforma"),
                            rs.getInt("anio_lanzamiento"),
                            rs.getString("genero"),
                            rs.getString("clasificacion"),
                            rs.getString("estado"),
                            rs.getBoolean("incluye_manual"),
                            rs.getInt("max_jugadores"));
                    juegos.add(catalogo);
                } else if (rs.getInt("id_tipo") == 3) {
                    Clasico clasico = new Clasico(rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("titulo"),
                            rs.getString("plataforma"),
                            rs.getInt("anio_lanzamiento"),
                            rs.getString("genero"),
                            rs.getString("clasificacion"),
                            rs.getString("estado"),
                            rs.getInt("anios_antiguedad"),
                            rs.getString("region"));
                    juegos.add(clasico);
                }
            }
            return juegos;
        } catch (SQLException e) {
            throw new ValidacionException("No se ha podido acceder a la base de datos.");
        }
    }

    @Override
    public void insertarJuego(Juego juego) {
        String sql = "INSERT INTO juego(id_tipo, codigo, titulo, plataforma, anio_lanzamiento, genero, clasificacion, estado, semanas_desde_lanzamiento, es_deluxe, incluye_manual, max_jugadores, anios_antiguedad, region) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(2, juego.getCodigo());
            ps.setString(3, juego.getTitulo());
            ps.setString(4, juego.getPlataforma());
            ps.setInt(5, juego.getAnioLanzamiento());
            ps.setString(6, juego.getGenero());
            ps.setString(7, juego.getClasificacion());
            ps.setString(8, juego.getEstado());
            if (juego instanceof Estreno) {
                Estreno estreno = (Estreno) juego;
                ps.setInt(1, 1);
                ps.setInt(9, estreno.getSemanasDesdeLanzamiento());
                ps.setBoolean(10, estreno.isDeluxe());
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            } else if (juego instanceof Catalogo) {
                Catalogo catalogo = (Catalogo) juego;
                ps.setInt(1, 2);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
                ps.setBoolean(11, catalogo.isIncluyeManual());
                ps.setInt(12, catalogo.getMaxJugadores());
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            } else {
                Clasico clasico = (Clasico) juego;
                ps.setInt(1, 3);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setInt(13, clasico.getAniosAntiguedad());
                ps.setString(14, clasico.getRegion());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron insertar los datos.");
        }
    }

    @Override
    public void actualizarJuego(Juego juego) {
        String sql = "UPDATE juego SET id_tipo=?, codigo=?, titulo=?, plataforma=?, anio_lanzamiento=?, genero=?, clasificacion=?, estado=?, semanas_desde_lanzamiento=?, es_deluxe=?, incluye_manual=?, max_jugadores=?, anios_antiguedad=?, region=? WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(2, juego.getCodigo());
            ps.setString(3, juego.getTitulo());
            ps.setString(4, juego.getPlataforma());
            ps.setInt(5, juego.getAnioLanzamiento());
            ps.setString(6, juego.getGenero());
            ps.setString(7, juego.getClasificacion());
            ps.setString(8, juego.getEstado());
            if (juego instanceof Estreno) {
                Estreno estreno = (Estreno) juego;
                ps.setInt(1, 1);
                ps.setInt(9, estreno.getSemanasDesdeLanzamiento());
                ps.setBoolean(10, estreno.isDeluxe());
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            } else if (juego instanceof Catalogo) {
                Catalogo catalogo = (Catalogo) juego;
                ps.setInt(1, 2);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
                ps.setBoolean(11, catalogo.isIncluyeManual());
                ps.setInt(12, catalogo.getMaxJugadores());
                ps.setNull(13, Types.INTEGER);
                ps.setNull(14, Types.VARCHAR);
            } else {
                Clasico clasico = (Clasico) juego;
                ps.setInt(1, 3);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.BOOLEAN);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
                ps.setInt(13, clasico.getAniosAntiguedad());
                ps.setString(14, clasico.getRegion());
            }
            ps.setInt(15, juego.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron actualizar los datos.");
        }
    }

    @Override
    public void eliminarJuego(int id) {
        String sql = "DELETE FROM juego WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo eliminar.");
        }
    }


}
