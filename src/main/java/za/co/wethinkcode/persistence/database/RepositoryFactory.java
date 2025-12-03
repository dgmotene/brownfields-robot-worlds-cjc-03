package za.co.wethinkcode.persistence.database;

import za.co.wethinkcode.persistence.database.dao.sqlite.MineDaoImplementation;
import za.co.wethinkcode.persistence.database.dao.sqlite.ObstacleDaoImplementation;
import za.co.wethinkcode.persistence.database.dao.sqlite.PitDaoImplementation;
import za.co.wethinkcode.persistence.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;

import java.sql.Connection;

public class RepositoryFactory {

    public static WorldRepository createWorldRepository() {
        Connection connection = DatabaseManager.getInstance().getConnection();

        return new WorldRepository(
                new WorldDaoImplementation(connection),
                new ObstacleDaoImplementation(connection),
                new PitDaoImplementation(connection),
                new MineDaoImplementation(connection)
        );
    }
}
