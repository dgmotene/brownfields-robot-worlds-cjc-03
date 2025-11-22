package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.world.World;

import java.sql.SQLException;

public interface WorldDao {
    public int save(World world) throws SQLException;
    public void clear() throws SQLException;
}
