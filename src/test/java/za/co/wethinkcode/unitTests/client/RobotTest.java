package za.co.wethinkcode.unitTests.client;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.robots.Robot;
import za.co.wethinkcode.domain.model.Direction;

public class RobotTest {
    private Robot robot;

    @BeforeEach
    void setUp() {
        robot = new Robot("TestBot", "Sniper", 0, 0, Direction.NORTH);
    }

    /**
     * Tests that the Robot constructor properly initializes all properties.
     * Verifies name, make, position, and direction are set correctly.
     */
    @Test
    public void constructor_InitializesCorrectly() {
        assertEquals("TestBot", robot.getName());
        assertEquals("Sniper", robot.getMake());
        assertEquals(0, robot.getX());
        assertEquals(Direction.NORTH, robot.getDirection());
    }

    /**
     * Tests that the Robot's toString method returns a properly formatted string.
     * This ensures that the Robot's state is correctly represented as a string.
     */
    @Test
    public void toString_ReturnsFormattedString() {
        String expected = "Robot[name=TestBot, make=Sniper, position=(0,0), facing=NORTH]";
        assertEquals(expected, robot.toString());
    }
}