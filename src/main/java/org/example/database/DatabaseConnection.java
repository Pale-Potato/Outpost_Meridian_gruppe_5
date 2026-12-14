package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/OutpostMeridian";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Åbner en forbindelse til MySQL-databasen. Den kaldende kode skal lukke forbindelsen
     * efter brug.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
