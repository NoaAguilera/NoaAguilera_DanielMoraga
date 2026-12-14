package org.example.rentagames.conexion;

import org.example.rentagames.dao.ValidacionException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConexion {
    private static final String URL = "jdbc:mysql://localhost:3306/rentagames";
    //private static final String URL = "jdbc:mysql://127.0.0.1:3306/rentagames";
    private static final String USER = "root";
    private static final String PASS = "system";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,USER,PASS);
    }

    static void main(String[] args){
        try(Connection con = DatabaseConexion.getConnection()){
            System.out.println("Conexion establecida");
        }catch (SQLException e){
            throw new ValidacionException("Hubo un error en la conexion a la base de datos.");
        }
    }
}
