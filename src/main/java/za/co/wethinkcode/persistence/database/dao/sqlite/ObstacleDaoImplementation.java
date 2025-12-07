package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.ObstacleDao;
import za.co.wethinkcode.domain.world.obstacles.Lake;
import za.co.wethinkcode.domain.world.obstacles.Mountain;
import za.co.wethinkcode.domain.world.obstacles.Obstacle;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the ObstacleDao interface.
 * Handles database operations for obstacle persistence including saving and loading obstacles.
 */
public class ObstacleDaoImplementation implements ObstacleDao {
    private final Connection connection;

    /**
     * Constructs an ObstacleDaoImplementation with the specified database connection.
     *
     * @param connection the database connection to use for obstacle operations
     */
    public ObstacleDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves an obstacle to the database associated with a specific world.
     *
     * @param obstacle the obstacle to save
     * @param worldId the ID of the world containing the obstacle
     * @throws SQLException if a database error occurs during save operation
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
     * Loads all obstacles associated with a specific world from the database.
     * Creates appropriate obstacle instances based on their stored type.
     *
     * @param worldId the ID of the world to load obstacles for
     * @return a list of obstacles in the specified world
     * @throws SQLException if a database error occurs during load operation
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
