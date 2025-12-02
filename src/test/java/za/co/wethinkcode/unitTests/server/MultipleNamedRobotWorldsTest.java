package za.co.wethinkcode.unitTests.server;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.persistence.database.dao.sqlite.WorldDaoImplementation;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.persistence.database.dao.WorldDao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MultipleNamedRobotWorldsTest {

    private WorldDao dao;

    /**
     * Test setup: creates a fresh in-memory SQLite DB before each test.
     * The schema must match exactly what the DAO expects.
     */
    @BeforeEach
    void setup() throws Exception {
        // Create a clean in-memory SQLite database for isolation
        Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");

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
}

