package com.apartmentrentalsystem.main.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Holds MySQL connection settings and opens database connections for repositories.
 */
public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/apartment_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public Connection connect() throws SQLException {
        return getConnection();
    }
}
