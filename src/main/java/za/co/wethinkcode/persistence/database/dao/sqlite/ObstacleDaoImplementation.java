package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.ObstacleDao;
import za.co.wethinkcode.domain.world.obstacles.Lake;
import za.co.wethinkcode.domain.world.obstacles.Mountain;
import za.co.wethinkcode.domain.world.obstacles.Obstacle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the {@link ObstacleDao} interface.
 * <p>
 * Provides methods to save and load {@link Obstacle} objects (including
 * {@link Lake} and {@link Mountain}) to and from a SQLite database.
 * Obstacles are associated with a specific world, identified by the world ID.
 */
public class ObstacleDaoImplementation implements ObstacleDao {

    private final Connection connection;

    /**
     * Creates a new ObstacleDaoImplementation with the given database connection.
     *
     * @param connection a valid {@link Connection} to a SQLite database
     */
    public ObstacleDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves an {@link Obstacle} to the database for a given world.
     *
     * @param obstacle the {@link Obstacle} to save
     * @param worldId  the ID of the world the obstacle belongs to
     * @throws SQLException if a database access error occurs
     */
    @Override
    public void save(Obstacle obstacle, int worldId) throws SQLException {
        String sql = "INSERT INTO obstacles (world_id, x, y, width, height, type) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            ps.setInt(2, obstacle.getX());
            ps.setInt(3, obstacle.getY());
            ps.setInt(4, obstacle.getWidth());
            ps.setInt(5, obstacle.getHeight());
            ps.setString(6, obstacle.getType());  // ← this saves "Mountain" or "Lake"
            ps.executeUpdate();
        }
    }

    /**
     * Loads all {@link Obstacle} objects for a specific world from the database.
     * <p>
     * This method reconstructs the correct subclass of {@link Obstacle} (either
     * {@link Lake} or {@link Mountain}) based on the saved "type" field.
     *
     * @param worldId the ID of the world
     * @return a {@link List} of {@link Obstacle} objects
     * @throws SQLException if a database access error occurs
     */
    @Override
    public List<Obstacle> load(int worldId) throws SQLException {
        List<Obstacle> obstacles = new ArrayList<>();
        String sql = "SELECT x, y, width, height, type FROM obstacles WHERE world_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int x = rs.getInt("x");
                    int y = rs.getInt("y");
                    int w = rs.getInt("width");
                    int h = rs.getInt("height");
                    String type = rs.getString("type");

                    Obstacle obs = switch (type) {
                        case "Lake" -> new Lake(x, y, w, h);
                        case "Mountain" -> new Mountain(x, y, w, h);
                        default -> new Mountain(x, y, w, h);
                    };
                    obstacles.add(obs);
                }
            }
        }
        return obstacles;
    }
}
