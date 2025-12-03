package za.co.wethinkcode.persistence.database.dao;

import za.co.wethinkcode.domain.world.obstacles.Pit;

import java.sql.SQLException;
import java.util.List;

public interface PitDao {
    void save(Pit pit, int worldId) throws SQLException;
    List<Pit> load(int worldId) throws SQLException;
}
