package org.example.rentagames.dao;

import org.example.rentagames.conexion.DatabaseConexion;
import org.example.rentagames.model.Socio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class SocioArchivoDAO implements SocioDAO {


    @Override
    public List<Socio> obtenerTodosSocios() {
        List<Socio> socios = new ArrayList<>();
        String sql = "SELECT * FROM socio;";
        try(Connection con = DatabaseConexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            ){
            while (rs.next()){
                Socio socio = new Socio(rs.getInt("id"),
                                        rs.getString("rut"),
                                        rs.getString("nombre_completo"),
                                        rs.getLong("telefono"));
                socios.add(socio);
            }
            return socios;
        }catch (SQLException e){
            throw new ValidacionException("No se ha podido acceder a la base de datos.");
        }
    }

    @Override
    public void insertarSocio(Socio socio) {
        String sql = "INSERT INTO socio(rut, nombre_completo, telefono) VALUES(?, ?, ?);";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setLong(3, socio.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron insertar los datos.");
        }
    }

    @Override
    public void actualizarSocio(Socio socio) {
        String sql = "UPDATE socio SET rut=?, nombre_completo=?, telefono=? WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setLong(3, socio.getTelefono());
            ps.setInt(4, socio.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron actualizar los datos.");
        }
    }

    @Override
    public void eliminarSocio(int id) {
        String sqlArriendo = "SELECT COUNT(*) FROM arriendo WHERE id_socio=?;";
        String sql = "DELETE FROM socio WHERE id=?;";
        try (Connection con = DatabaseConexion.getConnection();
             PreparedStatement psArriendo = con.prepareStatement(sqlArriendo);
             PreparedStatement ps = con.prepareStatement(sql);
        ) {
            psArriendo.setInt(1, id);
            try (ResultSet rs = psArriendo.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new ValidacionException("Este socio tiene un arriendo. No se puede eliminar.");
                }
            }
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron eliminar los datos.");
        }
    }


}
