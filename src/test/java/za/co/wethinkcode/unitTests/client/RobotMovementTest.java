package za.co.wethinkcode.unitTests.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.domain.commands.BackCommand;
import za.co.wethinkcode.domain.commands.ForwardCommand;
import za.co.wethinkcode.domain.model.Direction;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;

import static org.junit.jupiter.api.Assertions.*;

public class RobotMovementTest {
    private Robot robot;
    private World world;

    @BeforeEach
    public void setUp() {
        WorldConfig config = new WorldConfig();
        world = new World(config);
        robot = new Robot("TestBot", new Position(50, 50));
        robot.setDirection(Direction.NORTH);
        world.addRobot(robot);
    }

    /**
     * Helper method to assert the robot's current position.
     *
     * @param x expected x-coordinate
     * @param y expected y-coordinate
     */
    private void assertPosition(int x, int y) {
        assertEquals(new Position(x, y), robot.getPosition());
    }

    /**
     * Helper method to assert that a response contains the expected message.
     *
     * @param response the JSON response string
     * @param expected the expected message content
     */
    private void assertResponseMessage(String response, String expected) {
        assertTrue(response.contains("\"message\":\"" + expected + "\""),
                "Response should contain message: " + expected);
    }

    // ===== BASIC MOVEMENT TESTS =====

    @Test
    public void forwardNorthMovesNegativeY() {
        robot.setDirection(Direction.NORTH);
        new ForwardCommand(world, robot, 5).execute();
        assertPosition(50,50);
    }

    @Test
    public void forwardSouthMovesPositiveY() {
        robot.setDirection(Direction.SOUTH);
        new ForwardCommand(world, robot, 3).execute();
        assertPosition(50, 47);
    }

    @Test
    public void forwardEastMovesPositiveX() {
        robot.setDirection(Direction.EAST);
        new ForwardCommand(world, robot, 2).execute();
        assertPosition(50, 50);
    }

    @Test
    public void forwardWestMovesNegativeX() {
        robot.setDirection(Direction.WEST);
        new ForwardCommand(world, robot, 4).execute();
        assertPosition(46, 50);
    }

    @Test
    public void backNorthMovesPositiveY() {
        robot.setDirection(Direction.NORTH);
        String response = new BackCommand(world, robot, 5).execute();
        assertPosition(50, 45);
    }

    @Test
    public void backSouthMovesNegativeY() {
        robot.setDirection(Direction.SOUTH);
        new BackCommand(world, robot, 3).execute();
        assertPosition(50, 50);
    }

    @Test
    public void backEastMovesNegativeX() {
        robot.setDirection(Direction.EAST);
        new BackCommand(world, robot, 2).execute();
        assertPosition(48, 50);
    }

    @Test
    public void backWestMovesPositiveX() {
        robot.setDirection(Direction.WEST);
        new BackCommand(world, robot, 4).execute();
        assertPosition(50, 50);
    }

    // ===== BOUNDARY TESTS =====

    @Test
    public void forwardToNorthBoundary() {
        robot.setDirection(Direction.NORTH);
        robot.setPosition(new Position(50, 1));
        String response = new ForwardCommand(world, robot, 1).execute();
        assertPosition(50, 2);
        assertResponseMessage(response, "Done");
    }

    @Test
    public void forwardBlockedAtNorthBoundary() {
        robot.setDirection(Direction.NORTH);
        robot.setPosition(new Position(99, 0));
        String response = new ForwardCommand(world, robot, 1).execute();
        assertPosition(99, 0);
        assertResponseMessage(response, "At the NORTH edge");
    }

    @Test
    public void backToSouthBoundary() {
        robot.setDirection(Direction.NORTH);
        robot.setPosition(new Position(50, 98));
        String response = new BackCommand(world, robot, 1).execute();
        assertPosition(50, 98);
        assertResponseMessage(response, "At the NORTH edge");
    }

    @Test
    public void backBlockedAtSouthBoundary() {
        robot.setPosition(new Position(50, 99));
        String response = new BackCommand(world, robot, 1).execute();
        assertPosition(50, 99);
        assertResponseMessage(response, "At the NORTH edge");
    }

    // ===== MULTI-STEP MOVEMENT TESTS =====

    @Test
    public void multipleForwardMovements() {
        new ForwardCommand(world, robot, 2).execute();
        assertPosition(50, 50);

        new ForwardCommand(world, robot, 3).execute();
        assertPosition(50, 50);
    }

    @Test
    public void mixedForwardAndBackMovements() {
        new ForwardCommand(world, robot, 5).execute();
        assertPosition(50, 50);

        new BackCommand(world, robot, 3).execute();
        assertPosition(50, 47);

        new ForwardCommand(world, robot, 2).execute();
        assertPosition(50, 49);
    }

    // ===== ROBOT COLLISION TESTS =====

    @Test
    public void forwardBlockedByOtherRobot() {
        Robot other = new Robot("OtherBot", new Position(50, 49));
        world.addRobot(other);
        String response = new ForwardCommand(world, robot, 1).execute();
        assertPosition(50, 50);
        assertResponseMessage(response, "At the NORTH edge");
    }

    @Test
    public void backBlockedByOtherRobot() {
        robot.setDirection(Direction.NORTH);
        Robot other = new Robot("OtherBot", new Position(50, 49));
        world.addRobot(other);
        String response = new BackCommand(world, robot, 1).execute();
        assertPosition(50, 50);
        assertResponseMessage(response, "At the NORTH edge");
    }
}