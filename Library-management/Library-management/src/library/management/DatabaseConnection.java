/*
 * DatabaseConnection.java
 * Centralized database connection utility for Library Management System
 */
package library.management;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class to manage database connections.
 * Centralizes database credentials and connection logic.
 * 
 * @author ruhama
 */
public class DatabaseConnection {
    
    // Database configuration - change these values for your setup
    private static final String DB_URL = "jdbc:mysql://localhost:3306/library";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    
    private static final java.util.logging.Logger logger = 
            java.util.logging.Logger.getLogger(DatabaseConnection.class.getName());
    
    // Static block to load the driver once
    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            logger.log(java.util.logging.Level.SEVERE, "MySQL JDBC Driver not found", e);
        }
    }
    
    /**
     * Gets a new database connection.
     * @return Connection object or null if connection fails
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            logger.log(java.util.logging.Level.SEVERE, "Failed to connect to database", e);
            return null;
        }
    }
    
    /**
     * Closes a database connection safely.
     * @param conn The connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.log(java.util.logging.Level.WARNING, "Error closing connection", e);
            }
        }
    }
    
    /**
     * Tests if the database connection works.
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        Connection conn = getConnection();
        if (conn != null) {
            closeConnection(conn);
            return true;
        }
        return false;
    }
}
