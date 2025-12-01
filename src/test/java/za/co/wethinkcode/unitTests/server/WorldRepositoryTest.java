package za.co.wethinkcode.unitTests.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.server.database.DatabaseManager;
import za.co.wethinkcode.server.database.repository.WorldRepository;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.WorldConfig;
import za.co.wethinkcode.server.world.obstacles.Mine;
import za.co.wethinkcode.server.world.obstacles.Mountain;
import za.co.wethinkcode.server.world.obstacles.Pit;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the WorldRepository class.
 *
 * This class ensures that worlds can be correctly saved to and loaded from
 * the database, including all types of obstacles (Mountains, Pits, and Mines).
 * It uses an in-memory SQLite database so that tests do not affect real data.
 * **/
public class WorldRepositoryTest {

    private WorldRepository repo;

    /**
     * Note: Each test starts with a fresh database setup to guarantee isolation.
     * **/
    @BeforeEach
    public void setup() {
        // Reset the database singleton
        DatabaseManager.resetForTests();

        // create an in-memory SQLite database
        DatabaseManager manager = DatabaseManager.getInstance("jdbc:sqlite::memory:");

        // Create our test repository (no real files)
        repo = new WorldRepositoryFactoryForTests(manager.getConnection()).create();
    }

    /**
     * The tests cover:
     * Saving a world with obstacles.
     * Loading a world by name and verifying its properties.
     * Ensuring that the loaded world contains the expected number of obstacles.
     * **/
    @Test
    public void testSaveAndLoadWorld() throws SQLException {
        // Create world
        WorldConfig config = new WorldConfig();
        config.setWorldSize(100);
        World world = new World(config);

        // Add obstacles
        world.getObstacles().add(new Mountain(10,10,4,4));
        world.getObstacles().add(new Pit(20,20,2,2));
        world.getObstacles().add(new Mine(5,5));

        repo.saveWorld(world, "testWorld");

        World loaded = repo.loadWorld("testWorld");

        assertNotNull(loaded);
        assertEquals(100, loaded.getWidth());
        assertEquals(12, loaded.getObstacles().size());
    }
}
