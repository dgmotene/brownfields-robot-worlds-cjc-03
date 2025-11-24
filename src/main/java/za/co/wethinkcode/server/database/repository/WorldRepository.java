// src/main/java/za/co/wethinkcode/server/database/repository/WorldRepository.java

package za.co.wethinkcode.server.database.repository;

import za.co.wethinkcode.server.database.dao.*;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.obstacles.Mine;
import za.co.wethinkcode.server.world.obstacles.Obstacle;
import za.co.wethinkcode.server.world.obstacles.Pit;
import za.co.wethinkcode.server.model.Robot;

import java.sql.SQLException;
import java.util.List;

public class WorldRepository {

    private final WorldDao worldDao;
    private final ObstacleDao obstacleDao;
    private final PitDao pitDao;
    private final MineDao mineDao;
    private final RobotDao robotDao;

    public WorldRepository(WorldDao worldDao,
                           ObstacleDao obstacleDao,
                           PitDao pitDao,
                           MineDao mineDao,
                           RobotDao robotDao) {
        this.worldDao = worldDao;
        this.obstacleDao = obstacleDao;
        this.pitDao = pitDao;
        this.mineDao = mineDao;
        this.robotDao = robotDao;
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
            if (obstacle instanceof Pit pit) {
                pitDao.save(pit, worldId);
            } else if (obstacle instanceof Mine mine) {
                mineDao.save(mine, worldId);
            } else {
                obstacleDao.save(obstacle, worldId);
            }
        }

        for (Robot robot : world.getRobots()) {
            robotDao.save(robot, worldId);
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

        List<Robot> robots = robotDao.loadAll(worldId);
        world.setRobots(robots);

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