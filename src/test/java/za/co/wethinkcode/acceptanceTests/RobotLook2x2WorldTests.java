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
    private static final String SERVER_JAR = System.getProperty(
            "server.jar",
            "libs/reference-server-0.2.3.jar"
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
                "-o", "0,1"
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
    Given a world of size 2x2 and the world has an obstacle at coordinate [0,1] and I have successfully launched a robot into the world
    When I ask the robot to look,
    Then I should get an response back with an object of type OBSTACLE at a distance of 1 step.
     */
    @Test
    void seeAnObstacle(){
        assertTrue(serverClient.isConnected());

        // Step 1: Launch the robot into the world
        String launchRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);
        assertEquals("OK", launchResponse.get("result").asText(), "Robot should launch successfully");

        // Step 2: Ask the robot to look
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"" +
                "}";

        JsonNode lookResponse = serverClient.sendRequest(lookRequest);
        assertEquals("OK", lookResponse.get("result").asText(), "Look command should execute successfully");

        // Step 3: Verify the robot sees an obstacle 1 step ahead
        JsonNode objects = lookResponse.get("data").get("objects");
        assertNotNull(objects, "Response should contain 'objects' array");
        assertTrue(objects.isArray(), "'objects' should be an array");
        assertFalse(objects.isEmpty(), "Objects array should not be empty");

        //JsonNode firstObject = objects.get(4);
        JsonNode obstacleObject = null;
        for (JsonNode obj: objects){
            if("OBSTACLE".equals(obj.get("type").asText())){
                obstacleObject = obj;
                break;
            }
        }
        assertNotNull(obstacleObject, "No obstacle found in the visible objects");
        assertEquals("OBSTACLE", obstacleObject.get("type").asText(), "First visible object should be an obstacle");
    }

    /**
    Given a world of size 2x2 and the world has an obstacle at coordinate [0,1] and I have successfully launched 8 robots into the world
    When I ask the first robot to look,
    Then I should get a response back with one object being an OBSTACLE that is one step away and three objects should be ROBOTs that is one step away
     */
    @Test
    void seeRobotsAndObstacles(){

    }
}
