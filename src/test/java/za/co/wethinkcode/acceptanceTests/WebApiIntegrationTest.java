package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.api.WebApi;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.WorldConfig;
import za.co.wethinkcode.server.ServerConsole;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the WebApi REST endpoints.
 * Tests HTTP requests and responses for world management and robot operations.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WebApiIntegrationTest {

    private static final int TEST_PORT = 8081;
    private static final String BASE_URL = "http://localhost:" + TEST_PORT;

    private WebApi webApi;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;

    /**
     * Sets up the test environment before all tests.
     * Initializes WebApi server, HTTP client, and test world.
     */
    @BeforeAll
    void setUp() throws IOException {
        // Create test world
        WorldConfig config = new WorldConfig();
        World testWorld = new World(config);
        ServerConsole.setInitialWorld(testWorld);

        // Start WebApi on test port
        webApi = new WebApi(TEST_PORT);

        // Initialize HTTP client and JSON mapper
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        objectMapper = new ObjectMapper();

        // Wait for server to start
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Cleans up resources after all tests complete.
     */
    @AfterAll
    void tearDown() {
        if (webApi != null) {
            webApi.stop();
        }
    }

    /**
     * Tests GET /world endpoint returns current world state.
     */
    @Test
    void getCurrentWorld_ReturnsWorldDump() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/world"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());

        JsonNode jsonResponse = objectMapper.readTree(response.body());
        assertTrue(jsonResponse.has("result"));
        assertEquals("OK", jsonResponse.get("result").asText());
        assertTrue(jsonResponse.has("data"));
    }

    /**
     * Tests POST /robot/{name} endpoint launches a robot successfully.
     */
    @Test
    void launchRobot_ValidRequest_ReturnsSuccess() throws Exception {
        String robotConfig = """
            {
                "type": "shooter",
                "shields": "3",
                "shots": "5"
            }
            """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/robot/TestBot"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(robotConfig))
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        assertEquals(201, response.statusCode());

        JsonNode jsonResponse = objectMapper.readTree(response.body());
        assertEquals("OK", jsonResponse.get("result").asText());
        assertTrue(jsonResponse.has("data"));
        assertTrue(jsonResponse.has("state"));
    }

    /**
     * Tests POST /robot/{name} endpoint with invalid data returns error.
     */
    @Test
    void launchRobot_InvalidRequest_ReturnsError() throws Exception {
        String invalidConfig = "invalid json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/robot/ErrorBot"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(invalidConfig))
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());

        JsonNode jsonResponse = objectMapper.readTree(response.body());
        assertTrue(jsonResponse.has("error"));
    }

    /**
     * Tests GET /world/{name} endpoint with non-existent world returns 404.
     */
    @Test
    void loadSavedWorld_NonExistent_Returns404() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/world/NonExistentWorld"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        assertEquals(404, response.statusCode());

        JsonNode jsonResponse = objectMapper.readTree(response.body());
        assertTrue(jsonResponse.has("error"));
        assertTrue(jsonResponse.get("error").asText().contains("not found"));
    }

    /**
     * Tests that duplicate robot launch returns appropriate error.
     */
    @Test
    void launchRobot_DuplicateName_ReturnsError() throws Exception {
        String robotConfig = """
            {
                "type": "defender",
                "shields": "5",
                "shots": "3"
            }
            """;

        // Launch first robot
        HttpRequest request1 = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/robot/DuplicateBot"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(robotConfig))
                .build();

        HttpResponse<String> response1 = httpClient.send(request1,
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response1.statusCode());

        // Try to launch duplicate
        HttpRequest request2 = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/robot/DuplicateBot"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(robotConfig))
                .build();

        HttpResponse<String> response2 = httpClient.send(request2,
                HttpResponse.BodyHandlers.ofString());
        assertEquals(400, response2.statusCode());

        JsonNode jsonResponse = objectMapper.readTree(response2.body());
        assertEquals("ERROR", jsonResponse.get("result").asText());
    }

    /**
     * Tests that WebApi handles concurrent requests properly.
     */
    @Test
    void concurrentRequests_HandlesProperly() throws Exception {
        // Launch multiple robots concurrently
        Thread[] threads = new Thread[3];
        boolean[] results = new boolean[3];

        for (int i = 0; i < 3; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    String robotConfig = """
                        {
                            "type": "sniper",
                            "shields": "2",
                            "shots": "8"
                        }
                        """;

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(BASE_URL + "/robot/ConcurrentBot" + index))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(robotConfig))
                            .build();

                    HttpResponse<String> response = httpClient.send(request,
                            HttpResponse.BodyHandlers.ofString());

                    results[index] = response.statusCode() == 201;
                } catch (Exception e) {
                    results[index] = false;
                }
            });
        }

        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }

        // Wait for completion
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify all succeeded
        for (boolean result : results) {
            assertTrue(result, "Concurrent robot launch should succeed");
        }
    }
}
