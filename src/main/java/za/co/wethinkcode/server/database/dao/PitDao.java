package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.world.obstacles.Pit;

import java.sql.SQLException;

public interface PitDao {
    void save(Pit pit, int worldId) throws SQLException;
}
