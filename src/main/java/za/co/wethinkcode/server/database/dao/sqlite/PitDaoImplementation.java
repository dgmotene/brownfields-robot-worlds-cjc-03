package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.PitDao;
import za.co.wethinkcode.server.world.obstacles.Pit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PitDaoImplementation implements PitDao {
    private final Connection connection;

    public PitDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Pit pit, int worldId) throws SQLException {
        String sql = "INSERT INTO pits (world_id, x, y, width, height) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            ps.setInt(2, pit.getX());
            ps.setInt(3, pit.getY());
            ps.setInt(4, pit.getWidth());
            ps.setInt(5, pit.getHeight());
            ps.executeUpdate();
        }
    }
}
