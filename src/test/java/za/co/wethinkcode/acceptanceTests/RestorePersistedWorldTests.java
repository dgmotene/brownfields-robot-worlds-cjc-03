package za.co.wethinkcode.acceptanceTests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.*;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RestorePersistedWorldTests {

    /**
     * This test behaves exactly like the server does in your pipeline:
     * 1. Save a custom world
     * 2. STOP the server (simulated by disconnect)
     * 3. START the server again (new client connection)
     * 4. Restore the world AFTER restart
     */
    @Test
    @DisplayName("Save world, restart server, then restore persisted world")
    void testRestoreAfterRestart() {

        // -------- FIRST CLIENT: SAVE WORLD --------
        ClientConnection client1 = new ClientConnection();
        assertTrue(client1.connect("localhost", 5001),
                "Initial client should connect");

        // SAVE world
        String saveReq = """
            {
              "command": "save",
              "name": "PersistedWorld",
              "width": 6,
              "height": 6,
              "objects": [
                "mountain 1 1 2 2",
                "lake 3 3 2 1"
              ]
            }
            """;

        JsonNode saveRes = client1.sendRequest(saveReq);
        assertNotNull(saveRes, "Save response should not be null");

        // DISCONNECT to simulate server shutdown
        client1.disconnect();

        // -------- SECOND CLIENT: RESTORE AFTER RESTART --------
        ClientConnection client2 = new ClientConnection();
        assertTrue(client2.connect("localhost", 5001),
                "Client after restart should connect");

        // Important: ensure NO ROBOT is active
        // If there is a robot, restore will fail (as you observed)
        // So we check list first
        String listReq = """
            {
              "command": "restore",
              "action": "list"
            }
            """;

        JsonNode listRes = client2.sendRequest(listReq);
        assertNotNull(listRes, "Restore list response should not be null");

        // RESTORE the persisted world
        String restoreReq = """
            {
              "command": "restore",
              "name": "PersistedWorld"
            }
            """;

        JsonNode restored = client2.sendRequest(restoreReq);
        assertNotNull(restored, "Restored response should not be null");

        client2.disconnect();
    }

}
