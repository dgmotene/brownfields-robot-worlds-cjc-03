package za.co.wethinkcode.server.database;

import za.co.wethinkcode.server.database.dao.sqlite.MineDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.ObstacleDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.PitDaoImplementation;
import za.co.wethinkcode.server.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.server.database.repository.WorldRepository;
import za.co.wethinkcode.server.database.dao.sqlite.RobotDaoImplementation;


import java.sql.Connection;

public class RepositoryFactory {

    public static WorldRepository createWorldRepository() {
        Connection connection = DatabaseManager.getInstance().getConnection();

        return new WorldRepository(
                new WorldDaoImplementation(connection),
                new ObstacleDaoImplementation(connection),
                new PitDaoImplementation(connection),
                new MineDaoImplementation(connection),
                new RobotDaoImplementation(connection)
                );
    }
}
