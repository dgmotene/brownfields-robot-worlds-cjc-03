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
 * SQLite implementation of the MineDao interface.
 * Handles database operations for mine persistence including saving and loading mines.
 */
public class MineDaoImplementation implements MineDao {
    private final Connection connection;

    /**
     * Constructs a MineDaoImplementation with the specified database connection.
     *
     * @param connection the database connection to use for mine operations
     */
    public MineDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a mine to the database associated with a specific world.
     *
     * @param mine the mine to save
     * @param worldId the ID of the world containing the mine
     * @throws SQLException if a database error occurs during save operation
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
     * Loads all mines associated with a specific world from the database.
     *
     * @param worldId the ID of the world to load mines for
     * @return a list of mines in the specified world
     * @throws SQLException if a database error occurs during load operation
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
