package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.world.obstacles.Obstacle;

import java.sql.SQLException;

public interface ObstacleDao {
    public void save(Obstacle obstacle, int worldId) throws SQLException;
}
