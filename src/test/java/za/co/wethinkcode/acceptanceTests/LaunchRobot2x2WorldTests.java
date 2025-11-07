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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

/**
 * As a player,
 * I want to launch my robot in the 2x2 robot world
 * So that I can break the record for the most robot kills
 */
public class LaunchRobot2x2WorldTests {
    private static final String SERVER_JAR = System.getProperty(
            "server.jar",
            "target/robot-world-0.0.2-jar-with-dependencies.jar"
    );
    private static final int BASE_PORT = 5000;
    private static int nextPort = BASE_PORT;

    private static final Logger logger = Logger.getLogger(RobotLookTests.class.getName());

    private ClientConnection serverClient;
    private Process serverProcess;
    private int port;


    @BeforeEach
    void startServerAndConnect() throws IOException, InterruptedException {
        port = nextPort++;
        logger.info("Starting server on port: " + port);

        ProcessBuilder pb = new ProcessBuilder(
                "java", "-jar", SERVER_JAR,
                "-p", String.valueOf(port),
                "-s", "2",
                "-o", "1,1"
        );
        pb.redirectErrorStream(true);
        serverProcess = pb.start();

        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(serverProcess.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logger.info("[SERVER] " + line);
                }
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Error reading server output", e);
            }
        }).start();

        TimeUnit.MILLISECONDS.sleep(2000);

        serverClient = new ClientConnection();
        assertTrue(serverClient.connect("localhost", port),
                "Client should connect to server on port " + port);
    }

    @AfterEach
    void stopServerAndDisconnect() {
        if (serverClient != null) serverClient.disconnect();
        if (serverProcess != null && serverProcess.isAlive()) {
            serverProcess.destroyForcibly();
            try {
                serverProcess.waitFor(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
    Given a world of size 2x2 and robot "HAL" has already been launched into the world
    When I launch robot "R2D2" into the world,
    Then the launch should be successful and a randomly allocated position of R2D2 should be returned.
     */
    @Test
    void canLaunchAnotherRobot(){
        // Given that I am connected to a running Robot World server,
        assertTrue(serverClient.isConnected());

        // and robot "HAL" has already been launched into the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";
        JsonNode firstLaunch = serverClient.sendRequest(request);
        assertEquals("OK", firstLaunch.get("result").asText());

        // When I launch robot "R2D2" into the world,
        String secondRequest = "{" +
                " \"robot\": \"R2D2\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"-1\",\"-1\"]" +
                "}";
        JsonNode secondLaunch = serverClient.sendRequest(secondRequest);

        System.out.println("First launch response: " + firstLaunch.toPrettyString());
        System.out.println("Second launch response: " + secondLaunch.toPrettyString());

        // Then the launch should be successful,
        assertNotNull(secondLaunch.get("result"));
        assertEquals("OK", secondLaunch.get("result").asText());

        // and a randomly allocated position of R2D2 should be returned.
        assertNotNull(secondLaunch.get("data"));
        assertNotNull(secondLaunch.get("data").get("position"));


        int x = secondLaunch.get("data").get("position").get(0).asInt();
        int y = secondLaunch.get("data").get("position").get(1).asInt();

        // Validate that it's within world bounds
        assertTrue(x >= -1 && x <= 1, "X coordinate should be within world bounds");
        assertTrue(y >= -1 && y <= 1, "Y coordinate should be within world bounds");

        // ensure R2D2 is not on top of HAL
        int halX = firstLaunch.get("data").get("position").get(0).asInt();
        int halY = firstLaunch.get("data").get("position").get(1).asInt();
        assertFalse(x == halX && y == halY, "R2D2 should not be placed on top of HAL");
    }


    /**
    Given a world of size 2x2 and I have successfully launched 9 robots into the world
    When I launch one more robot,
    Then I should get an error response back with the message "No more space in this world"
     */
    @Test
    void worldWithoutObstacleIsFull(){
        assertTrue(serverClient.isConnected());

        for (int i = 1; i <= 9; i++) {
            String robotName = "Robot" + i;
            String request = "{" +
                    " \"robot\": \"" + robotName + "\"," +
                    " \"command\": \"launch\"," +
                    " \"arguments\": [\"shooter\"]" +
                    "}";
            JsonNode response = serverClient.sendRequest(request);

            assertEquals("OK", response.get("result").asText());
        }

        // Step 2: Attempt to launch the 10th robot
        String request = "{" +
                " \"robot\": \"Robot10\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);

        // Step 3: Verify the world is full
        assertEquals("ERROR", response.get("result").asText());

        assertEquals("No more space in this world",
                response.get("data").get("message").asText());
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
        return serverClient.sendRequest(request);
    }


    /**
    Given a world of size 2x2 and the world has an obstacle at coordinate [1,1]
    When I launch 8 robots into the world,
    Then each robot cannot be in position [1,1].
     */
    @Test
    void launchRobotsInWorldWithAnObstacle(){

    }
}
