package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Obstacle;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object (DAO) interface for {@link Obstacle} entities.
 * <p>
 * Provides methods for saving and retrieving obstacles associated with a specific world in the database.
 */
public interface ObstacleDao {
    void save(Obstacle obstacle, int worldId) throws SQLException;
    List<Obstacle> load(int worldId) throws SQLException;
}
