package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Pit;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for pit persistence operations.
 * Defines methods for saving and loading pits from persistent storage.
 */
public interface PitDao {
    void save(Pit pit, int worldId) throws SQLException;
    List<Pit> load(int worldId) throws SQLException;
}
