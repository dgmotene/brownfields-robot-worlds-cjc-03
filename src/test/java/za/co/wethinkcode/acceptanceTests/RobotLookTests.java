package za.co.wethinkcode.acceptanceTests;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;
//import za.co.wethinkcode.utils.RobotWorldClient;
//import za.co.wethinkcode.utils.RobotWorldJsonClient;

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
                "-s", "1"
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

        logger.info("Sending launch request: " + request);

        JsonNode response = serverClient.sendRequest(request);

        logger.info("Received launch response: " + response.toPrettyString());

        // Then I should get a valid response from the server
        assertNotNull(response.get("result"));
        assertEquals("OK", response.get("result").asText());

        //When I send a "look" command to the server
        String lookRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"look\"," +
                " \"arguments\": []" +
                "}";

        logger.info("Sending look request: " + lookRequest);

        JsonNode lookResponse = serverClient.sendRequest(lookRequest);

        logger.info("Received look response: " + lookResponse.toPrettyString());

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
