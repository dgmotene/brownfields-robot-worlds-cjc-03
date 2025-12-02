package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Obstacle;

import java.sql.SQLException;
import java.util.List;

public interface ObstacleDao {
    public void save(Obstacle obstacle, int worldId) throws SQLException;
    List<Obstacle> load(int worldId) throws SQLException;
}
