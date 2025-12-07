package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.MineDao;
import za.co.wethinkcode.persistence.database.dao.ObstacleDao;
import za.co.wethinkcode.persistence.database.dao.PitDao;
import za.co.wethinkcode.persistence.database.dao.WorldDao;
import za.co.wethinkcode.persistence.database.dao.*;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the WorldDao interface.
 * Handles database operations for world persistence including saving, loading, and managing worlds.
 */
public class WorldDaoImplementation implements WorldDao {

    private final Connection connection;

    /**
     * Constructs a WorldDaoImplementation with the specified database connection.
     *
     * @param connection the database connection to use for world operations
     */
    public WorldDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a world to the database with the specified name.
     *
     * @param world the world to save
     * @param name the name to assign to the world
     * @return the generated world ID
     * @throws SQLException if a database error occurs during save operation
     */
    @Override
    public int save(World world, String name) throws SQLException {
        String sql = "INSERT INTO worlds (name, width, height) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, world.getWidth());
            ps.setInt(3, world.getHeight());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Loads a world from the database by its ID, including all associated obstacles, pits, and mines.
     *
     * @param worldId the ID of the world to load
     * @return the loaded world, or null if not found
     * @throws SQLException if a database error occurs during load operation
     */
    @Override
    public World load(int worldId) throws SQLException {
        String sql = "SELECT width, height FROM worlds WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                int width = rs.getInt("width");
                int height = rs.getInt("height");

                WorldConfig config = new WorldConfig();
                config.setWorldSize(Math.max(width, height));
                World world = new World(config);

                // Clear any default obstacles
                world.getObstacles().clear();

                // Load obstacles, pits, mines
                ObstacleDao obstacleDao = new ObstacleDaoImplementation(connection);
                PitDao pitDao = new PitDaoImplementation(connection);
                MineDao mineDao = new MineDaoImplementation(connection);

                world.getObstacles().addAll(obstacleDao.load(worldId));
                world.getObstacles().addAll(pitDao.load(worldId));
                world.getObstacles().addAll(mineDao.load(worldId));

                return world;
            }
        }
    }

    /**
     * Retrieves the ID of a world by its name.
     *
     * @param name the name of the world
     * @return the ID of the world, or -1 if not found
     * @throws SQLException if a database error occurs during operation
     */
    @Override
    public int getIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM worlds WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : -1;
            }
        }
    }

    /**
     * Deletes a world from the database by its ID.
     *
     * @param worldId the ID of the world to delete
     * @throws SQLException if a database error occurs during delete operation
     */
    @Override
    public void deleteById(int worldId) throws SQLException {
        String sql = "DELETE FROM worlds WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            ps.executeUpdate();
        }
    }

    /**
     * Retrieves a list of all world names in the database.
     *
     * @return a list of world names
     * @throws SQLException if a database error occurs during operation
     */
    @Override
    public List<String> getAllNames() throws SQLException {
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM worlds ORDER BY id DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
        return names;
    }

    /**
     * Clears all worlds from the database.
     *
     * @throws SQLException if a database error occurs during operation
     */
    @Override
    public void clearAll() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("DELETE FROM worlds");
        }
    }


}