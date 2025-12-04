package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Mine;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object (DAO) interface for {@link Mine} entities.
 * <p>
 * Defines methods for saving and retrieving mines associated with a specific world in the database.
 */
public interface MineDao {
    void save(Mine mine, int worldId) throws SQLException;
    List<Mine> load(int worldId) throws SQLException;
}
