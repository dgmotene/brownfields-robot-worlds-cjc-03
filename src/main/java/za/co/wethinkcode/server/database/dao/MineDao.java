package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.world.obstacles.Mine;

import java.sql.SQLException;

public interface MineDao {
    void save(Mine mine, int worldId) throws SQLException;
}
