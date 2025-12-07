package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.*;

public class MineRobotTests {

    private final static int DEFAULT_PORT = 5000;
    private final static String DEFAULT_IP = "localhost";
    private final ClientConnection client = new ClientConnection();

    @BeforeEach
    void connectToServer() {
        client.connect(DEFAULT_IP, DEFAULT_PORT);
    }

    @AfterEach
    void disconnectFromServer() {
        client.disconnect();
    }

    /**
     * Tests that a robot can successfully place a mine after exhausting all ammunition.
     * Verifies the robot moves forward one step after mine placement.
     */
    @Test
    void placeMineWithoutGun() {
        // Launch robot with no shots (no gun)
        String launchRequest = "{" +
                "\"robot\": \"MINER\"," +
                "\"command\": \"launch\"," +
                "\"arguments\": [\"shooter\"]" +  // shooter has 5 shots
                "}";
        JsonNode launchResponse = client.sendRequest(launchRequest);
        assertEquals("OK", launchResponse.get("result").asText());

        // Fire all 5 shots
        for (int i = 0; i < 5; i++) {
            String fireRequest = "{" +
                    "\"robot\": \"MINER\"," +
                    "\"command\": \"fire\"," +
                    "\"arguments\": [\"0\",\"1\"]" +  // target coordinates
                    "}";
            JsonNode fireResponse = client.sendRequest(fireRequest);
            assertEquals("OK", fireResponse.get("result").asText());
        }

        // Attempt to place a mine after shots = 0
        String mineRequest = "{" +
                "\"robot\": \"MINER\"," +
                "\"command\": \"mine\"" +
                "}";
        JsonNode mineResponse = client.sendRequest(mineRequest);

        // Assert the server confirms successful mine placement
        assertEquals("OK", mineResponse.get("result").asText());
        assertNotNull(mineResponse.get("data"));
        assertTrue(mineResponse.get("data").get("message").asText().contains("Done"));

        // Robot should have moved forward by 1 step
        JsonNode state = mineResponse.get("state");
        assertNotNull(state);
        assertNotNull(state.get("position"));
        // Example if initial position (0,0) and direction NORTH
        assertEquals(0, state.get("position").get(0).asInt());
        assertEquals(1, state.get("position").get(1).asInt());
    }

    /**
     * Tests that a robot with remaining ammunition cannot place mines.
     * Verifies the appropriate error message is returned.
     */
    @Test
    void robotWithGunCannotMine() {
        // Launch robot with a weapon (e.g. "shooter")

        String launch = "{" +
                "\"robot\": \"GUNNER\"," +
                "\"command\": \"launch\"," +
                "\"arguments\": [\"shooter\"]" +
                "}";
        JsonNode launchResponse = client.sendRequest(launch);
        assertEquals("OK", launchResponse.get("result").asText());

        // Attempt to mine
        String mine = "{" +
                "\"robot\": \"GUNNER\"," +
                "\"command\": \"mine\"" +
                "}";
        JsonNode mineResponse = client.sendRequest(mine);

        // Assertions
        assertEquals("ERROR", mineResponse.get("result").asText());
        assertNotNull(mineResponse.get("data"));
        assertTrue(mineResponse.get("data")
                .get("message")
                .asText()
                .contains("cannot place mines, robot has a gun"));

        // Robot state should still be normal
        JsonNode state = mineResponse.get("state");
        assertNotNull(state);
        assertEquals("NORMAL", state.get("status").asText());
    }
}
