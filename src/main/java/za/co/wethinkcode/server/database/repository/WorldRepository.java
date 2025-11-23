package za.co.wethinkcode.server.database.repository;

import za.co.wethinkcode.server.database.dao.MineDao;
import za.co.wethinkcode.server.database.dao.ObstacleDao;
import za.co.wethinkcode.server.database.dao.PitDao;
import za.co.wethinkcode.server.database.dao.WorldDao;
import za.co.wethinkcode.server.world.World;
import za.co.wethinkcode.server.world.obstacles.Mine;
import za.co.wethinkcode.server.world.obstacles.Obstacle;
import za.co.wethinkcode.server.world.obstacles.Pit;

import java.sql.SQLException;

public class WorldRepository {
    private final WorldDao worldDao;
    private final ObstacleDao obstacleDao;
    private final PitDao pitDao;
    private final MineDao mineDao;

    public WorldRepository(WorldDao worldDao, ObstacleDao obstacleDao, PitDao pitDao, MineDao mineDao) {
        this.worldDao = worldDao;
        this.obstacleDao = obstacleDao;
        this.pitDao = pitDao;
        this.mineDao = mineDao;
    }

    public void saveWorld(World world) throws SQLException {
        int worldId = worldDao.save(world);

        for (Obstacle obstacle : world.getObstacles()) {
            if (obstacle instanceof Pit pit) {
                pitDao.save(pit, worldId);
            } else if (obstacle instanceof  Mine mine) {
                mineDao.save(mine, worldId);
            } else {
                obstacleDao.save(obstacle, worldId);
            }
        }
    }

    public World restoreWorld() throws SQLException {
        World loadedWorld = worldDao.load();
        if (loadedWorld == null) {
            throw new SQLException("No saved world found in database.");
        }
        return loadedWorld;
    }
    public void clearAll() throws SQLException {
        worldDao.clear();
    }
}
