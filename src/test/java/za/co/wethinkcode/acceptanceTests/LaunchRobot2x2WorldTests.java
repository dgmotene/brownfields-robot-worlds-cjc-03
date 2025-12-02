package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * As a player,
 * I want to launch my robot in the 2x2 robot world
 * So that I can break the record for the most robot kills
 */
public class LaunchRobot2x2WorldTests {
    private final static int DEFAULT_PORT = 5002;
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
     Given a world of size 2x2 and robot "HAL" has already been launched into the world
     When I launch robot "R2D2" into the world,
     Then the launch should be successful and a randomly allocated position of R2D2 should be returned.
     **/
    @Test
    void canLaunchAnotherRobot(){
        // Given that I am connected to a running Robot World server,
        assertTrue(client.isConnected());

        // and robot "HAL" has already been launched into the world
        String request = "{" +
                " \"robot\": \"HAL\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode firstLaunch = client.sendRequest(request);
        assertEquals("OK", firstLaunch.get("result").asText());

        // When I launch robot "R2D2" into the world,
        String secondRequest = "{" +
                " \"robot\": \"R2D2\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode secondLaunch = client.sendRequest(secondRequest);

        // Then the launch should be successful,
        assertNotNull(secondLaunch.get("result"));
        assertEquals("OK", secondLaunch.get("result").asText());

        System.out.println("First launch response: " + firstLaunch.toPrettyString());
        System.out.println("Second launch response: " + secondLaunch.toPrettyString());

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
     * Given a world of size 2x2 and I have successfully launched 9 robots into the world
     * When I launch one more robot,
     * Then I should get an error response back with the message "No more space in this world"
     */
    @Test
    void worldWithoutObstacleIsFull() {
        assertTrue(client.isConnected());

        for (int i = 1; i <= 9; i++) {
            String robotName = "Robot" + i;
            String request = "{" +
                    " \"robot\": \"" + robotName + "\"," +
                    " \"command\": \"launch\"," +
                    " \"arguments\": [\"shooter\"]" +
                    "}";
            JsonNode response = client.sendRequest(request);

            assertEquals("OK", response.get("result").asText());
        }

        // Step 2: Attempt to launch the 10th robot
        String request = "{" +
                " \"robot\": \"Robot10\"," +
                " \"command\": \"launch\"," +
                " \"arguments\": [\"shooter\"]" +
                "}";
        JsonNode response = client.sendRequest(request);

        // Step 3: Verify the world is full
        assertEquals("ERROR", response.get("result").asText());

        assertEquals("No more space in this world",
                response.get("data").get("message").asText());
    }
}
