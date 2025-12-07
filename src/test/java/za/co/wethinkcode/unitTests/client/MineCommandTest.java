package za.co.wethinkcode.unitTests.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.domain.commands.MineCommand;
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

    /**
     * Tests that a robot without a gun can successfully place a mine at an empty position.
     * Verifies the command returns success and appropriate message.
     */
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

    /**
     * Tests that mine placement fails when the robot's position is blocked by an obstacle.
     * Verifies the command returns an error with appropriate message.
     */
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
