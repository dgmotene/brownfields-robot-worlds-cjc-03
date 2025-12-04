package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.MineDao;
import za.co.wethinkcode.domain.world.obstacles.Mine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the {@link MineDao} interface.
 * <p>
 * Provides methods to save and load {@link Mine} objects to and from a SQLite database.
 * Mines are associated with a specific world, identified by the world ID.
 */
public class MineDaoImplementation implements MineDao {

    private final Connection connection;

    /**
     * Creates a new MineDaoImplementation with the given database connection.
     *
     * @param connection a valid {@link Connection} to a SQLite database
     */
    public MineDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a {@link Mine} to the database for a given world.
     *
     * @param mine the {@link Mine} to save
     * @param worldId the ID of the world the mine belongs to
     * @throws SQLException if a database access error occurs
     */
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

    /**
     * Loads all {@link Mine} objects for a specific world from the database.
     *
     * @param worldId the ID of the world
     * @return a {@link List} of {@link Mine} objects
     * @throws SQLException if a database access error occurs
     */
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
