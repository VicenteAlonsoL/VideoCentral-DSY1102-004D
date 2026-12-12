package org.example.videocentral.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/videocentral";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main (String[] args) {
        try(Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión establecida....");
        } catch (SQLException e) {
            e.printStackTrace();

        }
    }
}
