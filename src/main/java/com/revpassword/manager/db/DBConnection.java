package com.revpassword.manager.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static Connection connection = null;       // Oracle production connection
    private static Connection testConnection = null;   // H2 test connection

    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "system";
    private static final String PASSWORD = "root";

    // Main connection getter
    public static Connection getConnection() throws Exception {
        // If test connection is set, return it
        if (testConnection != null) {
            return testConnection;
        }
        // Create new Oracle connection
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // --- Methods for testing ---

    public static void setTestConnection(Connection conn) {
        testConnection = conn;
    }

    public static void clearTestConnection() {
        testConnection = null;
    }

    public static Connection getTestConnection() {
        return testConnection;
    }
}
