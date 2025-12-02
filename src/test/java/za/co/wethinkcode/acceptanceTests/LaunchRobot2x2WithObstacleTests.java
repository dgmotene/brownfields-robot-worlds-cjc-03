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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * As a player,
 * I want to launch my robot in the 2x2 robot world
 * So that I can break the record for the most robot kills
 */
public class LaunchRobot2x2WithObstacleTests {
    private final static int DEFAULT_PORT = 5004;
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
     Given a world of size 2x2 and the world has an obstacle at coordinate [1,1] and I have successfully launched 8 robots into the world
     When I launch one more robot,
     Then I should get an error response back with the message "No more space in this world"
     */
    @Test
    void worldWithObstacleIsFull() {
        launchMultipleRobots();
        JsonNode response = launchRobot("ExtraRobot");

        assertEquals("ERROR", response.get("result").asText());
        assertEquals("No more space in this world",
                response.get("data").get("message").asText());
    }

    // Helper method to launch multiple robots
    private void launchMultipleRobots() {
        for (int i = 1; i <= 8; i++) {
            String robotName = "Robot" + i;
            JsonNode response = launchRobot(robotName);
            assertEquals("OK", response.get("result").asText(),
                    "Expected Robot " + robotName + " to launch successfully");
        }
    }

    // Helper method to launch a single robot
    private JsonNode launchRobot(String name) {
        String request = "{ \"robot\": \"" + name + "\", " +
                "\"command\": \"launch\", " +
                "\"arguments\": [\"shooter\", \"5\", \"5\"] }";
        return client.sendRequest(request);
    }


    /**
     * Given a world of size 2x2 and the world has an obstacle at coordinate [1,1],
     * When I launch 8 robots into the world,
     * Then each robot cannot be in position [1,1].
     */
    @Test
    void launchRobotsInWorldWithAnObstacle() {
        // Step 1: Launch 8 robots into the world
        for (int i = 1; i <= 8; i++) {
            String launchRequest = "{" +
                    "\"robot\": \"HAL" + i + "\"," +
                    "\"command\": \"launch\"," +
                    "\"arguments\": [\"shooter\", \"5\", \"5\"]" +
                    "}";

            JsonNode launchResponse = client.sendRequest(launchRequest);
            assertEquals("OK", launchResponse.get("result").asText(), "Robot " + i + " failed to launch");

            // Step 2: Verify the robot is not placed at the obstacle location [1,1]
            JsonNode positionNode = launchResponse.get("state").get("position");
            assertTrue(positionNode.isArray() && positionNode.size() == 2,
                    "Position should be an array with two coordinates for Robot " + i);

            int x = positionNode.get(0).asInt();
            int y = positionNode.get(1).asInt();

            assertFalse(x == 1 && y == 1,
                    "Robot " + i + " should not be placed at the obstacle position [1,1], but was at [" + x + "," + y + "]");
        }
    }

}

