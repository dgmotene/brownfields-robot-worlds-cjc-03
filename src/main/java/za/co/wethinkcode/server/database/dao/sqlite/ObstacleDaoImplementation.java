package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.ObstacleDao;
import za.co.wethinkcode.server.world.obstacles.Obstacle;

import java.sql.*;

public class ObstacleDaoImplementation implements ObstacleDao {
    private final Connection connection;

    public ObstacleDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Obstacle obstacle, int worldId) throws SQLException {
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
}
