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
    void restoreEachWorldAndVerifyLayoutIsCorrect() {
        WorldConfig c1 = new WorldConfig();
        c1.setWorldSize(50);
        World w1 = new World(c1);

        WorldConfig c2 = new WorldConfig();
        c2.setWorldSize(100);
        World w2 = new World(c2);

        int id1 = dao.save(w1, "SmallWorld");
        int id2 = dao.save(w2, "LargeWorld");

        World loaded1 = dao.load(id1);
        World loaded2 = dao.load(id2);

        assertEquals(50, loaded1.getWidth());
        assertEquals(50, loaded1.getHeight());

        assertEquals(100, loaded2.getWidth());
        assertEquals(100, loaded2.getHeight());
    }

    @Test
    void confirmOverwriteOrRejectionWorksAsDesigned() {
        World w1 = new World(new WorldConfig());
        int id1 = dao.save(w1, "MyWorld");

        // Attempt to save again with SAME NAME
        World w2 = new World(new WorldConfig());
        int id2 = dao.save(w2, "MyWorld");

        assertNotEquals(id1, id2);

        List<String> names = dao.getAllNames();

        long count = names.stream().filter(n -> n.equals("MyWorld")).count();
        assertEquals(2, count);
    }
}
