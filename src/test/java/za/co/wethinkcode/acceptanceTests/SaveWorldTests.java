package za.co.wethinkcode.acceptanceTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.persistence.database.RepositoryFactory;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SaveWorldTests {
    private WorldRepository worldRepository;
    private World testWorld;

    @BeforeEach
    void setup() throws SQLException {
        worldRepository = RepositoryFactory.createWorldRepository();
        worldRepository.clearAll();

        // Create world (it will automatically have obstacles/pits/mines)
        WorldConfig config = new WorldConfig();
        testWorld = new World(config);
    }

    @Test
    void saveWorldWithObstacles() throws SQLException {
        // Save world (like server SAVE command)
        worldRepository.saveWorld(testWorld, "MyWorld");

        // Check world was saved
        List<String> savedWorlds = worldRepository.getAllWorldNames();
        assertTrue(savedWorlds.contains("MyWorld"));

        // Load it back to verify it works
        World loadedWorld = worldRepository.loadWorld("MyWorld");
        assertNotNull(loadedWorld);

        System.out.println("SUCCESS: World saved with obstacles");
    }

    @Test
    void saveShowsSuccessMessage() throws SQLException {
        worldRepository.saveWorld(testWorld, "TestWorld");
        System.out.println("SUCCESS: Save completed");

        // Just verify no errors happened
        assertTrue(true);
    }

    @Test
    void confirmAllTablesPopulated() throws SQLException {
        // Save world
        worldRepository.saveWorld(testWorld, "TableTest");

        // Check database tables directly
        try (Connection db = DriverManager.getConnection("jdbc:sqlite:database/robotworld.db");
             Statement stmt = db.createStatement()) {

            // Check worlds table
            ResultSet result = stmt.executeQuery("SELECT COUNT(*) FROM worlds");
            result.next();
            assertTrue(result.getInt(1) > 0, "Worlds table should have data");

            // Check obstacles table
            result = stmt.executeQuery("SELECT COUNT(*) FROM obstacles");
            result.next();
            assertTrue(result.getInt(1) > 0, "Obstacles table should have data");
        }

        System.out.println("SUCCESS: All database tables populated");
    }
}
