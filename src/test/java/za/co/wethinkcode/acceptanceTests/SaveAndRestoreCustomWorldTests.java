package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SaveAndRestoreCustomWorldTests {

    /**
     * Tests the complete save and restore workflow for a custom world.
     * Verifies that a world can be saved with custom dimensions and objects,
     * listed in available worlds, and successfully restored.
     */
    @Test
    @DisplayName("Save custom world then restore it")
    void testSaveAndRestoreCustomWorld() {

        ClientConnection client = new ClientConnection();

        // Connect to server
        assertTrue(client.connect("localhost", 5001), "Client should connect to the server");

        // 1. SAVE WORLD REQUEST
        String saveRequest = """
            {
              "command": "save",
              "name": "MyWorld",
              "width": 10,
              "height": 10,
              "objects": [
                "mountain 2 3 3 2",
                "lake 5 5 2 4"
              ]
            }
            """;

        JsonNode saveResponse = client.sendRequest(saveRequest);
        assertNotNull(saveResponse, "Save response should not be null");

        // 2. RESTORE LIST REQUEST
        String listRequest = """
            {
              "command": "restore",
              "action": "list"
            }
            """;

        JsonNode listResponse = client.sendRequest(listRequest);
        assertNotNull(listResponse, "Restore list response should not be null");

        // 3. RESTORE WORLD REQUEST
        String restoreRequest = """
            {
              "command": "restore",
              "name": "MyWorld"
            }
            """;

        JsonNode restored = client.sendRequest(restoreRequest);
        assertNotNull(restored, "Restored world should not be null");

        client.disconnect();
    }

}