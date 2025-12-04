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
 * SQLite implementation of the {@link PitDao} interface.
 * <p>
 * Provides methods to save and load {@link Pit} objects to and from a SQLite database.
 * Pits are associated with a specific world, identified by the world ID.
 */
public class PitDaoImplementation implements PitDao {

    private final Connection connection;

    /**
     * Creates a new PitDaoImplementation with the given database connection.
     *
     * @param connection a valid {@link Connection} to a SQLite database
     */
    public PitDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a {@link Pit} to the database for a given world.
     *
     * @param pit     the {@link Pit} object to save
     * @param worldId the ID of the world the pit belongs to
     * @throws SQLException if a database access error occurs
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
     * Loads all {@link Pit} objects for a specific world from the database.
     *
     * @param worldId the ID of the world
     * @return a {@link List} of {@link Pit} objects
     * @throws SQLException if a database access error occurs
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
