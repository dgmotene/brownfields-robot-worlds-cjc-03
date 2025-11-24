package za.co.wethinkcode.acceptanceTests;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.server.database.DatabaseManager;
import za.co.wethinkcode.server.database.repository.WorldRepository;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.WorldConfig;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SupportMultipleNamedRobotWorlds {

    @Test
    void saveMultipleNamesWithDifferentNames() throws Exception {
        World w1 = new World(new WorldConfig());
        World w2 = new World(new WorldConfig());

        int id1 = dao.save(w1, "World_A");
        int id2 = dao.save(w2, "World_B");

        assertNotEquals(id1, id2);
        assertTrue(id1 > 0);
        assertTrue(id2 > 0);

        List<String> names = dao.getAllNames();

        assertEquals(2, names.size());
        assertTrue(names.contains("World_A"));
        assertTrue(names.contains("World_B"));
    }

    @Test
    void confirmEachWorldIsStoredSeparately() {
        World w1 = new World(new WorldConfig());
        World w2 = new World(new WorldConfig());

        dao.save(w1, "FirstWorld");
        dao.save(w2, "SecondWorld");

        int id1 = dao.getIdByName("FirstWorld");
        int id2 = dao.getIdByName("SecondWorld");

        assertNotEquals(id1, id2);
        assertNotEquals(-1, id1);
        assertNotEquals(-1, id2);
    }

    @Test
    void RestoreEachWorldAndVerifyLayoutIsCorrect() {

    }

    @Test
    void confirmOverwriteOrRejectionWorksAsDesigned() {

    }
}
