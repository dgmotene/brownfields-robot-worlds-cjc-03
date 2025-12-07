package za.co.wethinkcode.acceptanceTests;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 *As a player
 * I want to look around the robots current position in the world
 * So that I can detect Obstacles in the world
 * */
public class RobotLookTests {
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
     * Tests that the look command returns only world edges when no obstacles
     * or other robots are present in the world.
     */
    @Test
    void LookCommandShouldSeeOnlyEdges(){
        //Given that I'm connected to a running robot worlds server
        //And the world is empty(No obstacles, no other robots)
        assertTrue(client.isConnected());

        //And my robot "HAL" is launched and active in the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";


        JsonNode response = client.sendRequest(request);


        // Then I should get a valid response from the server
        assertNotNull(response.get("result"));
        assertEquals("OK", response.get("result").asText());

        //When I send a "look" command to the server
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"," +
                " \"arguments\": []" +
                "}";

        JsonNode lookResponse = client.sendRequest(lookRequest);

        // Then I should get a valid response from the server
        assertNotNull(lookResponse.get("result"));
        assertEquals("OK", lookResponse.get("result").asText());

        //and the "Obstacles" list and the data should contain only edges of the world and their directions
        assertNotNull(lookResponse.get("data").get("objects"));
        assertTrue(lookResponse.get("data").get("objects").isArray());
        assertEquals(4, lookResponse.get("data").get("objects").size());
        assertEquals("EDGE",lookResponse.get("data").get("objects").get(0).get("type").asText());
        assertEquals("EDGE",lookResponse.get("data").get("objects").get(1).get("type").asText());
        assertEquals("EDGE",lookResponse.get("data").get("objects").get(2).get("type").asText());
        assertEquals("EDGE",lookResponse.get("data").get("objects").get(3).get("type").asText());

    }

}
