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

/**
 * As a player
 * I want to launch my robot in the online robot world
 * So that I can break the record for the most robot kills
 */
public class LaunchRobotTests {
    // private static final String REFERENCE_JAR = "target/robot-world-0.0.2-jar-with-dependencies.jar";
    private static final String SERVER_JAR = System.getProperty(
            "server.jar",
            "target/robot-world-0.0.2-jar-with-dependencies.jar"
    );

    private final static int BASE_PORT = 5000;
    private static int nextPort = BASE_PORT;
    private ClientConnection client;
    private Process serverProcess;
    private int port;

    //  Start server with CLI args: -p <port> -s 1
    @BeforeEach
    void startServerAndConnect() throws IOException, InterruptedException {
        // Assign unique port
        port = nextPort++;
        System.out.println("Starting server on port: " + port);

        // Build command
        ProcessBuilder pb = new ProcessBuilder(
                "java", "-jar", SERVER_JAR,
                "-p", String.valueOf(port),
                "-s", "1"
        );

        pb.redirectErrorStream(true); // merge stdout + stderr
        serverProcess = pb.start();

        // Optional: print server output for debugging
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(serverProcess.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[SERVER] " + line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // Wait for server to bind port
        TimeUnit.MILLISECONDS.sleep(2000);

        // Connect client
        client = new ClientConnection();
        assertTrue(client.connect("localhost", port),
                "Client should connect to server on port " + port);
    }

    //  Stop server and disconnect client
    @AfterEach
    void stopServerAndDisconnect() {
        if (client != null) {
            client.disconnect();
        }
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
    void validLaunchShouldSucceed(){
        // Given that I am connected to a running Robot Worlds server
        // And the world is of size 1x1 (The world is configured or hardcoded to this size)
        assertTrue(client.isConnected());

        // When I send a valid launch request to the server
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = client.sendRequest(request);

        // Then I should get a valid response from the server
        assertNotNull(response.get("result"));
        assertEquals("OK", response.get("result").asText());

        // And the position should be (x:0, y:0)
        assertNotNull(response.get("data"));
        assertNotNull(response.get("data").get("position"));
        assertEquals(0, response.get("data").get("position").get(0).asInt());
        assertEquals(0, response.get("data").get("position").get(1).asInt());

        // And I should also get the state of the robot
        assertNotNull(response.get("state"));
    }

    @Test
    void invalidLaunchShouldFail(){
        // Given that I am connected to a running Robot Worlds server
        assertTrue(client.isConnected());

        // When I send an invalid launch request with the command "luanch" instead of "launch"
        String request = "{" +
                "\"robot\": \"HAL\"," +
                "\"command\": \"luanch\"," +
                "\"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = client.sendRequest(request);

        // Then I should get an error response
        assertNotNull(response.get("result"));
        assertEquals("ERROR", response.get("result").asText());

        // And the message "Unsupported command"
        assertNotNull(response.get("data"));
        assertNotNull(response.get("data").get("message"));
        assertTrue(response.get("data").get("message").asText().contains("Unsupported command"));
    }

    /**
    * Given the world is a 1x1
    * And there is already 1 robot in the world
    * When I try to launch another robot then I should get an "ERROR" response
    * And the message "No more space in the world"
    */
    @Test
    void noSpaceForRobotLaunchShouldFail(){
        // Given that I am connected to a running Robot Worlds server
        // And the world is of size 1x1 (The world is configured or hardcoded to this size)
        assertTrue(client.isConnected());

        // When I send a valid launch request to the server
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = client.sendRequest(request);
        assertEquals("OK", response.get("result").asText());


        String request1 = "{" +
                " \"robot\": \"ROB1\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response1 = client.sendRequest(request1);

        // Then I should get a "ERROR" response from the server
        assertNotNull(response1.get("result"));
        assertEquals("ERROR", response1.get("result").asText());

        assertNotNull(response1.get("data"));
        assertEquals("No more space in this world", response1.get("data").get("message").asText());
    }


    /**
    * Given the robot named "HAL" is already in the world
    * When I try to launch another robot with the same name "HAL"
    * Then I should get an "ERROR" response
    * And the message "Too many of you in this world"
    */
    @Test
    void duplicateRobotNameShouldFail(){
        // Given that I am connected to a running Robot Worlds server
        assertTrue(client.isConnected());

        // Launch the first robot "HAL"
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode firstLaunch = client.sendRequest(request);
        assertEquals("OK", firstLaunch.get("result").asText());

        // When I try to launch another robot with the same name "HAL"
        String duplicateRequest = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode duplicateResponse = client.sendRequest(duplicateRequest);

        // Then I should get an error response
        assertNotNull(duplicateResponse.get("result"));
        assertEquals("ERROR", duplicateResponse.get("result").asText());

        // And the message should be "Too many of you in this world"
        assertNotNull(duplicateResponse.get("data"));
        assertEquals("Too many of you in this world", duplicateResponse.get("data").get("message").asText());
    }
}

