package za.co.wethinkcode.persistence.database.dao.sqlite;

import za.co.wethinkcode.persistence.database.dao.PitDao;
import za.co.wethinkcode.domain.world.obstacles.Pit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the PitDao interface.
 * Handles database operations for pit persistence including saving and loading pits.
 */
public class PitDaoImplementation implements PitDao {
    private final Connection connection;

    /**
     * Constructs a PitDaoImplementation with the specified database connection.
     *
     * @param connection the database connection to use for pit operations
     */
    public PitDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a pit to the database associated with a specific world.
     *
     * @param pit the pit to save
     * @param worldId the ID of the world containing the pit
     * @throws SQLException if a database error occurs during save operation
     */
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

    /**
     * Loads all pits associated with a specific world from the database.
     *
     * @param worldId the ID of the world to load pits for
     * @return a list of pits in the specified world
     * @throws SQLException if a database error occurs during load operation
     */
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
