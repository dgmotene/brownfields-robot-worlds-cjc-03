package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.MineDao;
import za.co.wethinkcode.server.world.obstacles.Mine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MineDaoImplementation implements MineDao {
    private final Connection connection;

    public MineDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Mine mine, int worldId) throws SQLException {
        String sql = "INSERT INTO mines (world_id, x, y) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, worldId);
            stmt.setInt(2, mine.getX());
            stmt.setInt(3, mine.getY());
            stmt.executeUpdate();
        }
    }
}
