package za.co.wethinkcode.unitTests.server;

import za.co.wethinkcode.server.database.dao.sqlite.ObstacleDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.server.database.repository.WorldRepository;

import java.sql.Connection;

public class WorldRepositoryFactoryForTests {

    private final Connection connection;

    public WorldRepositoryFactoryForTests(Connection connection) {
        this.connection = connection;
    }

    public WorldRepository create() {
        return new WorldRepository(
                new WorldDaoImplementation(connection),
                new ObstacleDaoImplementation(connection)
        );
    }
}
