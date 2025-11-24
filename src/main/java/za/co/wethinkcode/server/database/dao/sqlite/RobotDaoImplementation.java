package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.RobotDao;
import za.co.wethinkcode.server.model.Robot;
import za.co.wethinkcode.server.model.Position;
import za.co.wethinkcode.server.model.Direction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RobotDaoImplementation implements RobotDao {
    private final Connection connection;

    public RobotDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(Robot robot, int worldId) throws SQLException {
        String sql = "INSERT INTO robots (world_id, name, x, y, direction) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, worldId);
            stmt.setString(2, robot.getName());
            stmt.setInt(3, robot.getPosition().getX());
            stmt.setInt(4, robot.getPosition().getY());
            stmt.setString(5, robot.getDirection().name());
            stmt.executeUpdate();
        }
    }

    @Override
    public List<Robot> loadAll(int worldId) throws SQLException {
        List<Robot> robots = new ArrayList<>();
        String sql = "SELECT name, x, y, direction FROM robots WHERE world_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, worldId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    int x = rs.getInt("x");
                    int y = rs.getInt("y");
                    Direction direction = Direction.valueOf(rs.getString("direction"));

                    Robot robot = new Robot(name, new Position(x, y));
                    robot.setDirection(direction);
                    robots.add(robot);
                }
            }
        }

        return robots;
    }

    @Override
    public void clearByWorld(int worldId) throws SQLException {
        String sql = "DELETE FROM robots WHERE world_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, worldId);
            stmt.executeUpdate();
        }
    }
}
