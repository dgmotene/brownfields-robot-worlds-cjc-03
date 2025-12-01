package za.co.wethinkcode.server.database.repository;

import za.co.wethinkcode.server.database.dao.*;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.obstacles.Mine;
import za.co.wethinkcode.server.world.obstacles.Obstacle;
import za.co.wethinkcode.server.world.obstacles.Pit;

import java.sql.SQLException;
import java.util.List;

public class WorldRepository {

    private final WorldDao worldDao;
    private final ObstacleDao obstacleDao;

    public WorldRepository(WorldDao worldDao,
                           ObstacleDao obstacleDao) {
        this.worldDao = worldDao;
        this.obstacleDao = obstacleDao;
    }

    /**
     * Save the current world with a given name.
     * If a world with this name already exists → overwrite it (with warning).
     */
    public void saveWorld(World world, String name) throws SQLException {
        int existingId = worldDao.getIdByName(name);
        if (existingId != -1) {
            System.out.println("World '" + name + "' exists. Overwriting.");
            worldDao.deleteById(existingId);  // cascade deletes obstacles/pits/mines
        }

        int worldId = worldDao.save(world, name);

        for (Obstacle obstacle : world.getObstacles()) {
            obstacleDao.save(obstacle, worldId);  // ONLY ONE TABLE
        }

        System.out.println("Saved as '" + name + "'");
    }

    /**
     * Load a world by name.
     */
    public World loadWorld(String name) throws SQLException {
        int worldId = worldDao.getIdByName(name);
        if (worldId == -1) {
            System.out.println("No world named '" + name + "'");
            return null;
        }

        World world = worldDao.load(worldId);
        System.out.println("Loaded '" + name + "'");
        return world;
    }

    /**
     * List all saved world names.
     */
    public void listWorlds() throws SQLException {
        List<String> names = worldDao.getAllNames();
        if (names.isEmpty()) {
            System.out.println("No saved worlds");
        } else {
            System.out.println("Saved worlds:");
            for (String n : names) {
                System.out.println(" - " + n);
            }
        }
    }

    /**
     * Delete all saved worlds (kept for 'clear' command).
     */
    public void clearAll() throws SQLException {
        worldDao.clearAll();
        System.out.println("All saved worlds cleared");
    }
}