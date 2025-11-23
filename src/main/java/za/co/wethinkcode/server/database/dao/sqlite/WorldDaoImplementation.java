package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.MineDao;
import za.co.wethinkcode.server.database.dao.ObstacleDao;
import za.co.wethinkcode.server.database.dao.PitDao;
import za.co.wethinkcode.server.database.dao.WorldDao;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.WorldConfig;
import za.co.wethinkcode.server.world.obstacles.Obstacle;

import java.sql.*;

public class WorldDaoImplementation implements WorldDao {
    private final Connection connection;

    public WorldDaoImplementation(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int save(World world) throws SQLException {

        String sql = "INSERT INTO world (width, height) VALUES (?,?)";

        //Save world size
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setInt(1, world.getWidth());
            preparedStatement.setInt(2, world.getHeight());
            preparedStatement.executeUpdate();

            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    @Override
    public void clear() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("DELETE FROM world");
        }
    }


    @Override
    public World load() throws SQLException {
        String sql = "SELECT id, width, height FROM world ORDER BY id DESC LIMIT 1";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                return null; // no saved world
            }

            int worldId = rs.getInt("id");
            int savedWidth = rs.getInt("width");
            int savedHeight = rs.getInt("height");

            WorldConfig config = new WorldConfig();
            config.setWorldSize(Math.max(savedWidth, savedHeight)); // force saved size

            World world = new World(config);
            world.getObstacles().clear();

            // Load all obstacles from DB
            var obstacleDao = new ObstacleDaoImplementation(connection);
            var pitDao = new PitDaoImplementation(connection);
            var mineDao = new MineDaoImplementation(connection);

            world.getObstacles().addAll(obstacleDao.load(worldId));
            world.getObstacles().addAll(pitDao.load(worldId));
            world.getObstacles().addAll(mineDao.load(worldId));

            return world;
        }
    }

}
