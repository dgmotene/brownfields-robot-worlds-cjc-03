package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.World;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object (DAO) interface for {@link World} entities.
 * <p>
 * Provides methods for saving, loading, querying, and deleting worlds in the database.
 */
public interface WorldDao {

    int save(World world, String name) throws SQLException;
    World load(int worldId) throws SQLException;
    int getIdByName(String name) throws SQLException;
    void deleteById(int worldId) throws SQLException;
    List<String> getAllNames() throws SQLException;
    void clearAll() throws SQLException;
}
