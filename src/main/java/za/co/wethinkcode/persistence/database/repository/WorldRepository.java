package za.co.wethinkcode.persistence.database.repository;

import net.lemnik.eodsql.DataSet;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.domain.world.obstacles.*;
import za.co.wethinkcode.persistence.database.dao.*;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.persistence.database.orm.ObstacleDO;
import za.co.wethinkcode.persistence.database.orm.WorldDAI;
import za.co.wethinkcode.persistence.database.orm.WorldDO;

import java.sql.SQLException;
import java.util.List;

public class WorldRepository {

    private final WorldDAI dai;

    public WorldRepository(WorldDAI dai) {
        this.dai = dai;
    }

    /**
     * Save the current world with a given name.
     * If a world with this name already exists overwrite it (with warning).
     */
    public void saveWorld(World world, String name) throws SQLException {
        // Overwrite if exists
        dai.deleteByName(name);
        System.out.println("World '" + name + "' exists. Overwriting.");

        WorldDO worldDO = new WorldDO();
        worldDO.name = name;
        worldDO.width = world.getWidth();
        worldDO.height = world.getHeight();

        int worldId = dai.saveWorld(worldDO);

        for (Obstacle obstacle : world.getObstacles()) {
            ObstacleDO odo = new ObstacleDO();
            odo.x = obstacle.getX();
            odo.y = obstacle.getY();
            odo.width = obstacle.getWidth();
            odo.height = obstacle.getHeight();
            odo.type = obstacle.getClass().getSimpleName(); // "Pit", "Mine", "Lake", "Mountain"

            dai.saveObstacle(worldId, odo);
        }

        System.out.println("Saved as '" + name + "'");
    }

    /**
     * Load a world by name.
     */
    public World loadWorld(String name) throws SQLException {
        WorldDO worldDO = dai.getByName(name);
        if (worldDO == null) {
            System.out.println("No world named '" + name + "'");
            return null;
        }

        WorldConfig config = new WorldConfig();
        config.setWorldSize(Math.max(worldDO.width, worldDO.height));
        World loadedWorld = new World(config);
        loadedWorld.getObstacles().clear();

        List<ObstacleDO> obstacles = dai.getObstacles(worldDO.id);

        for (ObstacleDO o : obstacles) {
            Obstacle obs = switch (o.type) {
                case "Pit"     -> new Pit(o.x, o.y, o.width, o.height);
                case "Mine"    -> new Mine(o.x, o.y);
                case "Lake"    -> new Lake(o.x, o.y, o.width, o.height);
                default        -> new Mountain(o.x, o.y, o.width, o.height);
            };
            loadedWorld.getObstacles().add(obs);
        }


        System.out.println("Loaded '" + name + "'");
        return loadedWorld;
    }

    /**
     * List all saved world names.
     */
    public void listWorlds() throws SQLException {
        List<String> names = dai.getAllNames();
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
        dai.clearAll();
        System.out.println("All saved worlds cleared");
    }

    /**
     * Get all world names for testing purposes.
     */
    public List<String> getAllWorldNames() throws SQLException {
        return dai.getAllNames();
    }
}