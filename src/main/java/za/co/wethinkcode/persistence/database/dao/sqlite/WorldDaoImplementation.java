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
 * SQLite implementation of the {@link WorldDao} interface.
 * <p>
 * Provides methods to save, load, delete, and query {@link World} objects from a SQLite database.
 * This implementation also loads associated obstacles, pits, and mines when retrieving a world.
 */
public class WorldDaoImplementation implements WorldDao {

    private final Connection connection;

    /**
     * SQLite implementation of the {@link WorldDao} interface.
     * <p>
     * Provides methods to save, load, delete, and query {@link World} objects from a SQLite database.
     * This implementation also loads associated obstacles, pits, and mines when retrieving a world.
     */
    public WorldDaoImplementation(Connection connection) {
        this.connection = connection;
    }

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
     * Loads a {@link World} object by its ID, including its associated obstacles, pits, and mines.
     *
     * @param worldId the ID of the world to load
     * @return the {@link World} object, or {@code null} if no world exists with the given ID
     * @throws SQLException if a database access error occurs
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
     * @return the world ID if found, or -1 if no world exists with that name
     * @throws SQLException if a database access error occurs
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
     * @throws SQLException if a database access error occurs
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
     * Retrieves a list of all world names in the database, ordered by descending ID.
     *
     * @return a {@link List} of world names
     * @throws SQLException if a database access error occurs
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
     * Deletes all worlds from the database.
     *
     * @throws SQLException if a database access error occurs
     */
    @Override
    public void clearAll() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("DELETE FROM worlds");
        }
    }
}