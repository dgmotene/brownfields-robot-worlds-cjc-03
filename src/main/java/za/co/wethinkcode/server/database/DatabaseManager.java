package za.co.wethinkcode.server.database;

import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.obstacles.Obstacle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//minimal implementation with connection management and methods to clear and save world data
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:database/robotworld.db";

    private Connection connection;

    private Integer worldIdCache = null;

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

    //Clear existing world data (all tables)
    public void clearWorldData() throws SQLException {
        String[] tables = {"mines", "pits", "obstacles", "world"};
        for (String table : tables) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("DELETE FROM " + table);
            }
        }
        System.out.println("Cleared all world data from database.");
    }

    // Save world data - example method stub
    // You will need to implement actual logic to save the world and obstacles etc.
    public void saveWorld(World world) throws SQLException {

        //Save world size
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO world (width, height, name) VALUES (?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setInt(1, world.getWidth());
            preparedStatement.setInt(2, world.getHeight());
            preparedStatement.setString(3, World.getName());
            preparedStatement.executeUpdate();

            //Get generated world ID
            try (ResultSet rs = preparedStatement.getGeneratedKeys()) {
                if (rs.next()) {
                    int worldId = rs.getInt(1);

                    //Save obstacles, pits, mines with this worldId
                    for (Obstacle obstacle : world.getObstacles()) {
                        saveObstacle(obstacle, worldId);
                    }
                }
            }
        }
    }

    // Helper method stubs for saving each entity
    private void saveObstacle(Obstacle obstacle, int worldId) throws SQLException {
        String sql = "INSERT INTO obstacles (world_id, x, y, width, height) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            ps.setInt(2, obstacle.getX());
            ps.setInt(3, obstacle.getY());
            ps.setInt(4, obstacle.getWidth());
            ps.setInt(5, obstacle.getHeight());
            ps.executeUpdate();
        }
    }

    public World getWorld() throws SQLException {
        String sql = "SELECT id, width, height FROM world LIMIT 1";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int width = rs.getInt("width");
                int height = rs.getInt("height");

                // use the new constructor
                World world = new World(width, height);

                // store worldId temporarily (we will use it inside restoreWorld)
                worldIdCache = rs.getInt("id");

                return world;
            }
            return null;
        }
    }

}
