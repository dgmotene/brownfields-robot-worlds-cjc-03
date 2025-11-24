package za.co.wethinkcode.server.database.dao;

import za.co.wethinkcode.server.model.Robot;
import java.sql.SQLException;
import java.util.List;

public interface RobotDao {
    void save(Robot robot, int worldId) throws SQLException;
    List<Robot> loadAll(int worldId) throws SQLException;
    void clearByWorld(int worldId) throws SQLException;  // ← matches implementation
}
