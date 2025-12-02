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
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

/**
 *As a player
 * I want to look around the robots current position in the 2x2 world
 * So that I can detect Obstacles in the world
 * */
public class RobotLook2x2WorldTests {
    private final static int DEFAULT_PORT = 5003;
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
    Given a world of size 2x2 and the world has an obstacle at coordinate [0,1] and I have successfully launched a robot into the world
    When I ask the robot to look,
    Then I should get an response back with an object of type OBSTACLE at a distance of 1 step.
     */
    @Test
    void seeAnObstacle(){
        assertTrue(client.isConnected());

        // Step 1: Launch the robot into the world
        String launchRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";

        JsonNode launchResponse = client.sendRequest(launchRequest);
        assertEquals("OK", launchResponse.get("result").asText(), "Robot should launch successfully");

        // Step 2: Ask the robot to look
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"" +
                "}";

        JsonNode lookResponse = client.sendRequest(lookRequest);
        assertEquals("OK", lookResponse.get("result").asText(), "Look command should execute successfully");

        // Step 3: Verify the robot sees an obstacle 1 step ahead
        JsonNode objects = lookResponse.get("data").get("objects");
        assertNotNull(objects, "Response should contain 'objects' array");
        assertTrue(objects.isArray(), "'objects' should be an array");
        assertFalse(objects.isEmpty(), "Objects array should not be empty");

        //JsonNode firstObject = objects.get(4);
        JsonNode obstacleObject = null;
        for (JsonNode obj: objects){
            if("LAKE".equals(obj.get("type").asText())){
                obstacleObject = obj;
                break;
            }
        }
        assertNotNull(obstacleObject, "No obstacle found in the visible objects");
        assertEquals("LAKE", obstacleObject.get("type").asText(), "First visible object should be an obstacle");
    }

    /**
     * Given a world of size 2x2 and the world has an obstacle at coordinate [0,1]
     * and I have successfully launched 8 robots into the world,
     * When I ask the first robot to look,
     * Then I should get a response back with one object being an OBSTACLE that is one step away
     * and three objects being ROBOTs that are one step away.
     */
    @Test
    void seeRobotsAndObstacles() {
        // Step 1: Launch 8 robots into the world
        for (int i = 1; i <= 8; i++) {
            String launchRequest = "{" +
                    "\"robot\": \"HAL" + i + "\"," +
                    "\"command\": \"launch\"," +
                    "\"arguments\": [\"shooter\", \"5\", \"5\"]" +
                    "}";

            JsonNode launchResponse = client.sendRequest(launchRequest);
            assertEquals("OK", launchResponse.get("result").asText(), "Robot " + i + " failed to launch");
        }

        // Step 2: Ask the first robot to look
        String lookRequest = "{" +
                "\"robot\": \"HAL1\"," +
                "\"command\": \"look\"" +
                "}";

        JsonNode lookResponse = client.sendRequest(lookRequest);
        assertEquals("OK", lookResponse.get("result").asText(), "Look command should execute successfully");

        // Step 3: Validate that 'objects' array is present
        JsonNode objects = lookResponse.path("data").path("objects");
        assertTrue(objects.isArray(), "'objects' should be an array");
        assertTrue(objects.size() > 0, "Objects array should not be empty");

        // Step 4: Count how many robots and obstacles are visible
        int robotCount = 0;
        int obstacleCount = 0;

        for (JsonNode obj : objects) {
            String type = obj.path("type").asText();
            if ("LAKE".equals(type)) {
                obstacleCount++;
                // Optionally assert it’s one step away
                assertEquals(1, obj.path("distance").asInt(), "Obstacle should be one step away");
            } else if ("ROBOT".equals(type)) {
                robotCount++;
                // Optionally assert these robots are also one step away
                assertEquals(1, obj.path("distance").asInt(), "Robot should be one step away");
            }
        }

        // Step 5: Assert the expected counts
        assertEquals(1, obstacleCount, "There should be exactly one obstacle visible");
        assertEquals(3, robotCount, "There should be exactly three robots visible one step away");
    }

}
