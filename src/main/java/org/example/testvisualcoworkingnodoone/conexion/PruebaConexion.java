package org.example.testvisualcoworkingnodoone.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] arg) {
        try (Connection conexion = Conexion.getConnection()){
            System.out.println("Conexion OK: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.out.println("No conecta: " + e.getMessage());
        }
    }
}
