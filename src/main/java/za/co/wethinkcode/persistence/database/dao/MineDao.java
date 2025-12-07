package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Mine;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for mine persistence operations.
 * Defines methods for saving and loading mines from persistent storage.
 */
public interface MineDao {
    void save(Mine mine, int worldId) throws SQLException;
    List<Mine> load(int worldId) throws SQLException;
}
