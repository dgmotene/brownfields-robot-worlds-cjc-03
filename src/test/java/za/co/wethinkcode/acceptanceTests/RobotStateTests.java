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
    // private static final String REFERENCE_JAR = "target/robot-world-0.0.2-jar-with-dependencies.jar";
    private static final String SERVER_JAR = System.getProperty(
            "server.jar",
            "target/robot-world-0.0.2-jar-with-dependencies.jar"
    );

    private final static int BASE_PORT = 5000;
    private static int nextPort = BASE_PORT;
    private ClientConnection serverClient;
    private Process serverProcess;
    private int port;


    //  Start server with CLI args: -p <port> -s 1
    @BeforeEach
    void startServerAndConnect() throws IOException, InterruptedException {
        // Assign unique port
        port = nextPort++;
        System.out.printf("Starting %s on port: %d\n",SERVER_JAR, port);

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
        serverClient = new ClientConnection();
        assertTrue(serverClient.connect("localhost", port),
                "Client should connect to server on port " + port);
    }


    //  Stop server and disconnect client
    @AfterEach
    void stopServerAndDisconnect() {
        if (serverClient != null) {
            serverClient.disconnect();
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
    void robotExistsInWorld() {
        // Given that I am connected to a running robot world server
        assertTrue(serverClient.isConnected());

        // And my robot "HAL" is already in the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"0\",\"0\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);

        // When I send a state command for "HAL"
        String state = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"state\"," +
                " \"arguments\": [\"HAL\"]" +
                "}";
        JsonNode stateResponse = serverClient.sendRequest(state);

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

    
    @Test
    void robotNotInWorld() {
        // Given that I am connected to a running robot world server
        assertTrue(serverClient.isConnected());

        // And there is no robot "HAL" in the world
        // When I send a state command for "HAL"
        String state = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"state\"," +
                " \"arguments\": [\"HAL\"]" +
                "}";
        JsonNode stateResponse = serverClient.sendRequest(state);

        // Then I should get an error response
        assertNotNull(stateResponse.get("result"));
        assertEquals("ERROR", stateResponse.get("result").asText());

        // And the message "Robot does not exist"
        assertNotNull(stateResponse.get("data"));
        assertNotNull(stateResponse.get("data").get("message"));
        assertTrue(stateResponse.get("data").get("message").asText().contains("Robot does not exist"));

    }
}
