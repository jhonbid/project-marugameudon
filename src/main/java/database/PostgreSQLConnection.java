package main.java.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgreSQLConnection {
    // Sesuaikan dengan database PostgreSQL Anda
    // (port 5432 kalau pakai server PostgreSQL yang sama, 5433 kalau bikin instance terpisah)
    private static final String URL = "jdbc:postgresql://localhost:5432/marugameudon";
    private static final String USER = "postgres";
    private static final String PASSWORD = "yosua1234";

    public static Connection getConnection() throws SQLException {
        // Daftarkan driver secara eksplisit agar tidak bermasalah di setup tanpa build tool
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL Driver jar missing from lib/ folder", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
