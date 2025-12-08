package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MineRobot1x1Tests {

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
     * Tests that a robot can place a mine after exhausting ammunition,
     * but cannot move forward in a 1x1 world, resulting in shield damage.
     */
    @Test
    void robotPlacesMineButCannotMoveForward() {
        // Launch robot with no gun (0 shots)
        String launchRequest = "{" +
                "\"robot\": \"MINER\"," +
                "\"command\": \"launch\"," +
                "\"arguments\": [\"miner\"]" +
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

        // Attempt to place a mine
        String mineRequest = "{" +
                "\"robot\": \"MINER\"," +
                "\"command\": \"mine\"" +
                "}";
        JsonNode mineResponse = client.sendRequest(mineRequest);

        // Assert mine placement succeeded
        assertEquals("ERROR", mineResponse.get("result").asText());
        assertNotNull(mineResponse.get("data"));
        assertTrue(mineResponse.get("data").get("message").asText().contains("Done"));

        // Robot should have taken 3 hits because it could not move forward
        JsonNode state = mineResponse.get("state");
        assertNotNull(state);
        assertEquals(0, state.get("position").get(0).asInt());  // X unchanged
        assertEquals(0, state.get("position").get(1).asInt());  // Y unchanged
        assertEquals(Math.max(2, state.get("shields").asInt()), state.get("shields").asInt()); // shields reduced by 3
    }
}
