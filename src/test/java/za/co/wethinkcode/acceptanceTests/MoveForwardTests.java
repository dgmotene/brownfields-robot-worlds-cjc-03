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

/*
As a player,
I want to command my robot to move forward a specified number of steps
so that I can explore the world and not be a sitting duck in a battle.
*/
public class MoveForwardTests {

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
     * Tests that a robot attempting to move beyond the world boundary
     * receives an appropriate edge detection message.
     */
    @Test
    void moveAtEdgeOfWorld() {
        // Given that I am connected to a running robot world server
        assertTrue(client.isConnected());

        // And my robot "HAL" is already in the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";
        JsonNode response = client.sendRequest(request);

        // When I send a forward command for "HAL"
        String forward = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"forward\"," +
                " \"arguments\": [\"5\"]" +
                "}";
        JsonNode stateResponse = client.sendRequest(forward);

        // Then I should get a valid response from the server
        assertNotNull(stateResponse.get("result"));
        assertEquals("OK", stateResponse.get("result").asText());

        // And the message "At the NORTH edge"
        assertNotNull(stateResponse.get("data"));
        assertNotNull(stateResponse.get("data").get("message"));
        assertTrue(stateResponse.get("data").get("message").asText().contains("At the NORTH edge"));
    }
}
