package za.co.wethinkcode.unitTests.client;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.client.commands.TurnLeftCommand;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.model.Direction;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.world.World;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class TurnLeftCommandTest {
    private World world;
    private Robot robot;
    private TurnLeftCommand command;

    @BeforeEach
    void setUp() {
        //WorldConfig conf = new WorldConfig();
        world = new World(new WorldConfig());
        robot = new Robot("testBot", new Position(0, 0));
        command = new TurnLeftCommand(world, robot);
    }

    /**
     * Tests that getName method returns the correct command name.
     */
    @Test
    void getNameShouldReturnLeft() {
        assertEquals("left", command.getName());
    }

    /**
     * Tests that display method returns the correct display string.
     */
    @Test
    void displayShouldReturnTurnedLeft() {
        assertEquals("Turned left", command.display());
    }

    /**
     * Tests that execute method returns the correct JSON response.
     */
    @Test
    void executeShouldTurnNorthToWest() {
        robot.setDirection(Direction.NORTH);
        String response = command.execute();
        assertEquals(Direction.WEST, robot.getDirection());
        verifyResponse(response, Direction.WEST);
    }

    /**
     * Tests that turning left from west direction results in south direction.
     */
    @Test
    void executeShouldTurnWestToSouth() {
        robot.setDirection(Direction.WEST);
        String response = command.execute();
        assertEquals(Direction.SOUTH, robot.getDirection());
        verifyResponse(response, Direction.SOUTH);
    }

    /**
     * Tests that turning left from south direction results in east direction.
     */
    @Test
    void executeShouldTurnSouthToEast() {
        robot.setDirection(Direction.SOUTH);
        String response = command.execute();
        assertEquals(Direction.EAST, robot.getDirection());
        verifyResponse(response, Direction.EAST);
    }

    /**
     * Tests that turning left from east direction results in north direction.
     */
    @Test
    void executeShouldTurnEastToNorth() {
        robot.setDirection(Direction.EAST);
        String response = command.execute();
        assertEquals(Direction.NORTH, robot.getDirection());
        verifyResponse(response, Direction.NORTH);
    }

    /**
     * Verifies the JSON response for the turn left command.
     *
     * @param jsonResponse the JSON response string
     * @param expectedDirection the expected direction after turning left
     */
    private void verifyResponse(String jsonResponse, Direction expectedDirection) {
        JsonObject response = JsonParser.parseString(jsonResponse).getAsJsonObject();

        // Verify result
        assertEquals("OK", response.get("result").getAsString());

        // Verify data message
        JsonObject data = response.getAsJsonObject("data");
        assertEquals("Done", data.get("message").getAsString());

        // Verify state direction
        JsonObject state = response.getAsJsonObject("state");
        assertEquals(expectedDirection.toString(), state.get("direction").getAsString());

        // Verify state contains other required fields
        assertTrue(state.has("position"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }
}