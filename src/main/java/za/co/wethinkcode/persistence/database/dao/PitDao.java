package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Pit;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object (DAO) interface for {@link Pit} entities.
 * <p>
 * Provides methods for saving and retrieving pits associated with a specific world in the database.
 */
public interface PitDao {
    void save(Pit pit, int worldId) throws SQLException;
    List<Pit> load(int worldId) throws SQLException;
}
