package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.world.World;

import java.sql.SQLException;

public interface WorldDao {
    int save(World world) throws SQLException;
    void clear() throws SQLException;
    World load() throws SQLException;
}
