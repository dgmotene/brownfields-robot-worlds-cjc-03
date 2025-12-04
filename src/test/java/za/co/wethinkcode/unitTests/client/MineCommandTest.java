package za.co.wethinkcode.unitTests.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.commands.MineCommand;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.domain.world.obstacles.Mountain;

import static org.junit.jupiter.api.Assertions.*;

public class MineCommandTest {

    private World world;
    private Robot robot;

    @BeforeEach
    void setUp() {
        WorldConfig config = new WorldConfig();
        world = new World(config);

        robot = new Robot("Miner", new Position(5, 5));
        robot.setShields(5);
        robot.setShots(3);
        world.addRobot(robot);
    }

    @Test
    public void mineAtEmptyPosition() {
        // Reset robot to have no gun
        robot.setShots(0);

        MineCommand mineCommand = new MineCommand(world, robot);
        String result = mineCommand.execute();

        JsonObject response = JsonParser.parseString(result).getAsJsonObject();
        assertEquals("OK", response.get("result").getAsString());

        JsonObject data = response.getAsJsonObject("data");
        assertTrue(data.get("message").getAsString().contains("Done"));
    }

    @Test
    void mineBlockedByObstacle() {
        Mountain m = new Mountain(robot.getPosition().getX(), robot.getPosition().getY(), 1, 1);
        world.addObstacle(m);

        MineCommand mineCommand = new MineCommand(world, robot);
        String result = mineCommand.execute();

        JsonObject response = JsonParser.parseString(result).getAsJsonObject();
        assertEquals("ERROR", response.get("result").getAsString());

        JsonObject data = response.getAsJsonObject("data");
        assertTrue(data.get("message").getAsString().contains("cannot place mines"));
    }
}
