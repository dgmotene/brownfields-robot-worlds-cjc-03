package za.co.wethinkcode.server.database.dao.sqlite;

import za.co.wethinkcode.server.database.dao.WorldDao;
import za.co.wethinkcode.server.world.World;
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
}
