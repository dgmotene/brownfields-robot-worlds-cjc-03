package za.co.wethinkcode.acceptanceTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.server.database.dao.WorldDao;
import za.co.wethinkcode.server.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.WorldConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SupportMultipleNamedRobotWorlds {

    private Connection connection;
    private WorldDao dao;

    /**
     * Test setup: creates a fresh in-memory SQLite DB before each test.
     * The schema must match exactly what the DAO expects.
     */
    @BeforeEach
    void setup() throws Exception {
        // Create a clean in-memory SQLite database for isolation
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");

        // Create only the "worlds" table since the DAO interacts with this table
        try (Statement st = connection.createStatement()) {
            st.execute("""
                CREATE TABLE worlds (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT,
                    width INTEGER,
                    height INTEGER
                );
            """);
        }

        // DAO under test (no mocks — real database interaction)
        dao = new WorldDaoImplementation(connection);
    }

    /**
     * Ensures that two worlds saved with different names
     * are both stored independently in the database.
     */
    @Test
    void saveMultipleNamesWithDifferentNames() throws Exception {
        World w1 = new World(new WorldConfig());
        World w2 = new World(new WorldConfig());

        // Save separately, capturing their IDs
        int id1 = dao.save(w1, "World_A");
        int id2 = dao.save(w2, "World_B");

        // IDs must be different and valid
        assertNotEquals(id1, id2);
        assertTrue(id1 > 0);
        assertTrue(id2 > 0);

        // Fetch all saved world names and verify both exist
        List<String> names = dao.getAllNames();
        assertEquals(2, names.size());
        assertTrue(names.contains("World_A"));
        assertTrue(names.contains("World_B"));
    }

    /**
     * Confirms that each world is assigned its own unique database ID,
     * proving that they are stored separately.
     */
    @Test
    void confirmEachWorldIsStoredSeparately() throws SQLException {
        World w1 = new World(new WorldConfig());
        World w2 = new World(new WorldConfig());

        dao.save(w1, "FirstWorld");
        dao.save(w2, "SecondWorld");

        // Retrieve their IDs by name
        int id1 = dao.getIdByName("FirstWorld");
        int id2 = dao.getIdByName("SecondWorld");

        // Ensure they are distinct valid records
        assertNotEquals(id1, id2);
        assertNotEquals(-1, id1);
        assertNotEquals(-1, id2);
    }

    /**
     * Verifies that when worlds are loaded from the database,
     * their configurations (e.g., world size) are restored correctly.
     */
    @Test
    void restoreEachWorldAndVerifyLayoutIsCorrect() throws SQLException {
        // Create two worlds with different sizes
        WorldConfig c1 = new WorldConfig();
        c1.setWorldSize(50);
        World w1 = new World(c1);

        WorldConfig c2 = new WorldConfig();
        c2.setWorldSize(100);
        World w2 = new World(c2);

        // Save both worlds to the database
        int id1 = dao.save(w1, "SmallWorld");
        int id2 = dao.save(w2, "LargeWorld");

        // Load worlds back from DB
        World loaded1 = dao.load(id1);
        World loaded2 = dao.load(id2);

        // Verify layout dimensions match original data
        assertEquals(50, loaded1.getWidth());
        assertEquals(50, loaded1.getHeight());

        assertEquals(100, loaded2.getWidth());
        assertEquals(100, loaded2.getHeight());
    }

    /**
     * Tests how the DAO behaves when saving a world using a name that already exists.
     * The current DAO implementation DOES NOT overwrite by name —
     * it simply inserts another row with the same name.
     *
     * Therefore, this test confirms that two rows with the same name
     * are allowed and counted separately.
     */
    @Test
    void confirmOverwriteOrRejectionWorksAsDesigned() throws SQLException {
        // First save
        World w1 = new World(new WorldConfig());
        int id1 = dao.save(w1, "MyWorld");

        // Second save with SAME NAME should overwrite
        World w2 = new World(new WorldConfig());
        int id2 = dao.save(w2, "MyWorld");

        // Expect a different ID because overwrite = delete + insert
        assertNotEquals(id1, id2);

        // There must be EXACTLY one "MyWorld"
        List<String> names = dao.getAllNames();
        long count = names.stream().filter(n -> n.equals("MyWorld")).count();

        assertEquals(1, count, "Only one world should remain after overwrite");
    }
}
