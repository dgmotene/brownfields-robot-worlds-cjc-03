package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

/*@Description
 * As a player
 * I want to check the current state of the my robot in the world
 * So that I can monitor the position, direction, status
 * */
public class RobotStateTests {

    private final static int DEFAULT_PORT = 5001;
    private final static String DEFAULT_IP = "localhost";
    private final ClientConnection client = new ClientConnection();

    @BeforeEach
    void connectToServer(){
        client.connect(DEFAULT_IP, DEFAULT_PORT);
    }

    @AfterEach
    void disconnectFromServer(){
        client.disconnect();
    }

    /**
     * Tests that the state command returns correct robot information
     * when the robot exists in the world.
     */
    @Test
    void robotExistsInWorld() {
        // Given that I am connected to a running robot world server
        assertTrue(client.isConnected());

        // And my robot "HAL" is already in the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";
        JsonNode response = client.sendRequest(request);

        // When I send a state command for "HAL"
        String state = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"state\"," +
                " \"arguments\": [\"HAL\"]" +
                "}";
        JsonNode stateResponse = client.sendRequest(state);

        // Then I should get a valid response from the server
        assertNotNull(stateResponse.get("result"));
        assertEquals("OK", stateResponse.get("result").asText());

        // And I should also get the state of the robot
        // And the state should include the "position", "direction", "shields", "shots"
        assertNotNull(stateResponse.get("state"));
        assertEquals(0, stateResponse.get("state").get("position").get(0).asInt());
        assertEquals(0, stateResponse.get("state").get("position").get(1).asInt());
        assertEquals(0, stateResponse.get("state").get("shots").asInt());
        assertEquals(0, stateResponse.get("state").get("shields").asInt());
        assertEquals("NORTH", stateResponse.get("state").get("direction").asText());

    }

    /**
     * Tests that the state command returns an error message
     * when querying a robot that doesn't exist in the world.
     */
    @Test
    void robotNotInWorld() {
        // Given that I am connected to a running robot world server
        assertTrue(client.isConnected());

        // And there is no robot "HAL" in the world
        // When I send a state command for "HAL"
        String state = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"state\"," +
                " \"arguments\": [\"HAL\"]" +
                "}";
        JsonNode stateResponse = client.sendRequest(state);

        // Then I should get an error response
        assertNotNull(stateResponse.get("result"));
        assertEquals("ERROR", stateResponse.get("result").asText());

        // And the message "Robot does not exist"
        assertNotNull(stateResponse.get("data"));
        assertNotNull(stateResponse.get("data").get("message"));
        assertTrue(stateResponse.get("data").get("message").asText().contains("Robot does not exist"));

    }
}
