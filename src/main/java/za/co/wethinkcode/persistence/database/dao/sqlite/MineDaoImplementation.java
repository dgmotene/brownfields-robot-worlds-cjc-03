package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.MineDao;
import za.co.wethinkcode.domain.world.obstacles.Mine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public List<Mine> load(int worldId) throws SQLException {
        List<Mine> mines = new ArrayList<>();
        String sql = "SELECT x, y FROM mines WHERE world_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mines.add(new Mine(rs.getInt("x"), rs.getInt("y")));
                }
            }
        }
        return mines;
    }
}
