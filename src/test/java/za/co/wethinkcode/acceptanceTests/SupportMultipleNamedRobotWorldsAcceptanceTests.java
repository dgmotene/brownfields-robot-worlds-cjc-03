package za.co.wethinkcode.acceptanceTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.persistence.database.RepositoryFactory;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @Description
 * As a player or admin
 * I want to save and load multiple named robot worlds
 * So that I can switch between different world configurations
 */
public class SupportMultipleNamedRobotWorldsAcceptanceTests {
    private WorldRepository worldRepository;
    private World currentWorld;

    @BeforeEach
    void setup() throws SQLException {
        worldRepository = RepositoryFactory.createWorldRepository();
        worldRepository.clearAll();

        WorldConfig config = new WorldConfig();
        currentWorld = new World(config);
    }

    /**
     * Scenario:
     * Given two worlds with different names
     * When I save them both
     * Then both names should appear in the world list
     */
    @Test
    void saveMultipleWorldsWithDifferentNames() throws SQLException {
        // Save world A
        worldRepository.saveWorld(currentWorld, "World_A");

        // Save world B
        worldRepository.saveWorld(currentWorld, "World_B");

        // List all saved worlds
        List<String> worldNames = getAllWorldNames();

        assertEquals(2, worldNames.size());
        assertTrue(worldNames.contains("World_A"));
        assertTrue(worldNames.contains("World_B"));
    }

    /**
     * Scenario:
     * Given multiple saved worlds
     * When I load each world by its name
     * Then each world must restore the correct size/layout
     */
    @Test
    void restoreEachWorldAndVerifyLayout() throws SQLException {
        // Create and save small world (setWorldSize adds 1, so 49+1=50)
        WorldConfig smallConfig = new WorldConfig();
        smallConfig.setWorldSize(49);
        World smallWorld = new World(smallConfig);
        worldRepository.saveWorld(smallWorld, "SmallWorld");

        // Create and save large world (setWorldSize adds 1, so 99+1=100)
        WorldConfig largeConfig = new WorldConfig();
        largeConfig.setWorldSize(99);
        World largeWorld = new World(largeConfig);
        worldRepository.saveWorld(largeWorld, "LargeWorld");

        // Load and verify small world
        World loadedSmall = worldRepository.loadWorld("SmallWorld");
        assertNotNull(loadedSmall);
        assertEquals(49, loadedSmall.getWidth());
        assertEquals(49, loadedSmall.getHeight());

        // Load and verify large world
        World loadedLarge = worldRepository.loadWorld("LargeWorld");
        assertNotNull(loadedLarge);
        assertEquals(99, loadedLarge.getWidth());
        assertEquals(99, loadedLarge.getHeight());
    }

    /**
     * Scenario:
     * Given a world saved under a name
     * When I save another world with the same name
     * Then the system should overwrite the existing world
     */
    @Test
    void overwriteOrRejectHandled() throws SQLException {
        // First save
        worldRepository.saveWorld(currentWorld, "MyWorld");

        // Create a different world (setWorldSize adds 1, so 74+1=75)
        WorldConfig newConfig = new WorldConfig();
        newConfig.setWorldSize(74);
        World newWorld = new World(newConfig);

        // Second save with same name (should overwrite)
        worldRepository.saveWorld(newWorld, "MyWorld");

        // Verify only one world exists with that name
        List<String> worldNames = getAllWorldNames();
        long count = worldNames.stream().filter(name -> name.equals("MyWorld")).count();
        assertEquals(1, count, "Only one world should exist after overwrite");

        // Verify the overwritten world has the new size
        World loaded = worldRepository.loadWorld("MyWorld");
        assertEquals(74, loaded.getWidth());
    }

    /**
     * Scenario:
     * Given that saved worlds exist
     * When I request the list of saved worlds
     * Then each saved world should appear exactly once
     */
    @Test
    void confirmEachWorldIsStoredSeparately() throws SQLException {
        // Save two worlds
        worldRepository.saveWorld(currentWorld, "FirstWorld");
        worldRepository.saveWorld(currentWorld, "SecondWorld");

        // Get list of saved worlds
        List<String> worldNames = getAllWorldNames();

        assertEquals(2, worldNames.size());
        assertTrue(worldNames.contains("FirstWorld"));
        assertTrue(worldNames.contains("SecondWorld"));
    }

    /**
     * Helper method to get all world names from repository
     */
    private List<String> getAllWorldNames() throws SQLException {
        return worldRepository.getAllWorldNames();
    }

}
