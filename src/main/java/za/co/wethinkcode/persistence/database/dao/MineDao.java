package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Mine;

import java.sql.SQLException;
import java.util.List;

public interface MineDao {
    void save(Mine mine, int worldId) throws SQLException;
    List<Mine> load(int worldId) throws SQLException;
}
