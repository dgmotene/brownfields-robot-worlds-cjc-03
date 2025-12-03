package za.co.wethinkcode.persistence.database;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the database connection by loading the driver, opening the connection,
 * and providing a method to close it. Use this class to get a Connection for
 * your SQL operations. Query logic should be handled in a separate class.
 */
public class DatabaseManager {
    private final String DB_URL;
    private Connection connection;
    private static DatabaseManager instance;

    public DatabaseManager(String dbUrl) {
        this.DB_URL = dbUrl;
        loadDriver();
        connect();
        initializeSchema();
    }


    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager("jdbc:sqlite:database/robotworld.db");
        }
        return instance;
    }

    /**
     * Get the singleton instance with a custom DB URL (useful for tests)
     */
    public static synchronized DatabaseManager getInstance(String dbUrl) {
        if (instance == null) {
            instance = new DatabaseManager(dbUrl);
        }
        return instance;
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
            // Ensure directory exists
            File dbFile = new File(DB_URL.replace("jdbc:sqlite:", ""));
            File parentDir = dbFile.getParentFile();

            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                System.out.println("Created DB directory: " + parentDir.getAbsolutePath() + " = " + created);
            }

            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Connected to database: " + DB_URL);

        } catch (SQLException e) {
            System.err.println("Failed to connect to database.");
            e.printStackTrace();
        }
    }

    //Read and apply schema.sql
    private void initializeSchema() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("schema.sql")) {
            if (in == null) {
                throw new RuntimeException("Cannot find schema.sql on classpath!");
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sql.append(line).append("\n");
            }

            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql.toString());
            }

            System.out.println("Database schema initialized.");

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database schema.", e);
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
