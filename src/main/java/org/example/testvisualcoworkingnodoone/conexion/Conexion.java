package org.example.testvisualcoworkingnodoone.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private static final String URL = "jdbc:mysql://localhost:3306/coworking_nodo";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private Conexion(){

    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}