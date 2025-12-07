package za.co.wethinkcode.unitTests.client;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.domain.robots.Robot;
import za.co.wethinkcode.domain.robots.RobotMaker;

public class RobotMakerTest {

    /**
     * Tests that createRobot method properly creates a robot with valid input.
     * Verifies the robot has correct name, make, and default position.
     */
    @Test
    public void createRobot_ValidInput_ReturnsRobot() {
        RobotMaker maker = new RobotMaker();
        Robot robot = maker.createRobot("Bot1", "Defender");

        assertEquals("Bot1", robot.getName());
        assertEquals("Defender", robot.getMake());
        assertEquals(0, robot.getX()); // Default position
    }

    /**
     * Tests that getStandardMakes method returns the correct array of available robot makes.
     * Verifies all expected robot types are included in the correct order.
     */
    @Test
    public void getStandardMakes_ReturnsCorrectArray() {
        String[] expected = {"Sniper", "Defender", "Trunk", "Razor"};
        assertArrayEquals(expected, new RobotMaker().getStandardMakes());
    }
}