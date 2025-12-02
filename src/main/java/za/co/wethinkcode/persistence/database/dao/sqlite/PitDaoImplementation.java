package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.PitDao;
import za.co.wethinkcode.domain.world.obstacles.Pit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    @Override
    public List<Pit> load(int worldId) throws SQLException {
        List<Pit> pits = new ArrayList<>();
        String sql = "SELECT x, y, width, height FROM pits WHERE world_id = ?";  //I added width, height

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, worldId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pits.add(new Pit(
                            rs.getInt("x"),
                            rs.getInt("y"),
                            rs.getInt("width"),
                            rs.getInt("height")
                    ));
                }
            }
        }
        return pits;
    }
}
