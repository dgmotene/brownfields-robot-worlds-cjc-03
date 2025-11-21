package za.co.wethinkcode.server.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the database connection by loading the driver, opening the connection,
 * and providing a method to close it. Use this class to get a Connection for
 * your SQL operations. Query logic should be handled in a separate class.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:database/robotworld.db";
    private Connection connection;

    public DatabaseManager() {
        loadDriver();
        connect();
    }

    //Load SQLite JDBC Driver
    private void loadDriver() {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("SQLite JDBC driver loaded.");
        } catch (ClassNotFoundException ex) {
            System.err.println("Failed to load SQlite JDBC driver.");
            ex.printStackTrace();
        }
    }

    //Open database connection
    private void connect() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Connect to database: " + DB_URL);
        } catch (SQLException e) {
            System.err.println("Failed to connect to database.");
            e.printStackTrace();
        }
    }

    /**
     * Retrieve the active database connection.
     *
     * @return the open SQL Connection instance
     */
    public Connection getConnection() {
        return connection;
    }

    // Close database connection
    public void disconnect() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
