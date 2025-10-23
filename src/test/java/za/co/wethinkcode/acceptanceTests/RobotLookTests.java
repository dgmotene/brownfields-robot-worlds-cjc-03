package za.co.wethinkcode.acceptanceTests;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;
//import za.co.wethinkcode.utils.RobotWorldClient;
//import za.co.wethinkcode.utils.RobotWorldJsonClient;

import static org.junit.jupiter.api.Assertions.*;

/**
 *As a player
 * I want to look around the robots current position in the world
 * So that I can detect Obstacles in the world
 * */
public class RobotLookTests {
    private final static int DEFAULT_PORT = 5000;
    private final static String DEFAULT_IP = "localhost";
    private final ClientConnection serverClient = new ClientConnection();

    @BeforeEach
    void connectToServer(){
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
    }

    @AfterEach
    void disconnectFromServer(){
        serverClient.disconnect();
    }


    @Test
    void LookCommandShouldSeeOnlyEdges(){
        //Given that I'm connected to a running robot worlds server
        //And the world is empty(No obstacles, no other robots)
        assertTrue(serverClient.isConnected());

        //And my robot "HAL" is launched and active in the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);

        // Then I should get a valid response from the server
        assertNotNull(response.get("result"));
        assertEquals("OK", response.get("result").asText());

        //When I send a "look" command to the server
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"," +
                " \"arguments\": []" +
                "}";

        JsonNode lookResponse = serverClient.sendRequest(lookRequest);

        // Then I should get a valid response from the server
        assertNotNull(lookResponse.get("result"));
        assertEquals("OK", lookResponse.get("result").asText());

        //and the "Obstacles" list and the data should be empty
        assertNotNull(lookResponse.get("data").get("objects"));
        assertTrue(lookResponse.get("data").get("objects").isArray());
        assertEquals(4, lookResponse.get("data").get("objects").size());
    }

    @Test
    void LookCommandShouldDetectObstacleNorth() {
        // Given that I'm connected to a running robot worlds server
        assertTrue(serverClient.isConnected());

        // And my robot "HAL" is launched and active in the world
        String launchRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        assertNotNull(launchResponse.get("result"));
        assertEquals("OK", launchResponse.get("result").asText());

        // When I send a "look" command to the server
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"," +
                " \"arguments\": []" +
                "}";
        JsonNode lookResponse = serverClient.sendRequest(lookRequest);

        // Then I should get a valid "OK" response
        assertNotNull(lookResponse.get("result"));
        assertEquals("OK", lookResponse.get("result").asText());

        // And "objects" should include "type": "obstacle" at position (0,1)
        assertNotNull(lookResponse.get("data"));
        assertNotNull(lookResponse.get("data").get("objects"));

        boolean obstacleFound = false;
        for (JsonNode object : lookResponse.get("data").get("objects")) {
            String type = object.get("type").asText();
            int x = object.get("position").get(0).asInt();
            int y = object.get("position").get(1).asInt();
            if (type.equalsIgnoreCase("obstacle") && x == 0 && y == 1) {
                obstacleFound = true;
                break;
            }
        }

        assertTrue(obstacleFound, "Expected to find an obstacle at position (0,1)");
    }

}
