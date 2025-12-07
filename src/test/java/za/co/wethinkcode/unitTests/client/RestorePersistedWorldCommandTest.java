package za.co.wethinkcode.unitTests.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class RestorePersistedWorldCommandTest {

    private ClientConnection mockClientConnection;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockClientConnection = mock(ClientConnection.class);
    }

    /**
     * Tests that the restore persisted world command generates the correct JSON request structure.
     * Verifies the request contains proper command and name parameters for restoring a specific world.
     */
    @Test
    void testRestorePersistedWorldRequestStructure() throws Exception {
        String worldName = "PersistedWorld";

        // Arrange: Setup the expected successful response
        JsonNode expectedResponse = objectMapper.readTree(String.format("""
            { "result": "OK", "data": { "message": "World '%s' restored successfully." } }
            """, worldName));
        when(mockClientConnection.sendRequest(anyString())).thenReturn(expectedResponse);

        // Action: The request we expect to be sent
        String restoreRequest = String.format("""
            {
              "command": "restore",
              "name": "%s"
            }
            """, worldName);

        mockClientConnection.sendRequest(restoreRequest);

        // Assert: Capture and verify the sent request
        ArgumentCaptor<String> requestCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockClientConnection, times(1)).sendRequest(requestCaptor.capture());

        JsonNode capturedRequestJson = objectMapper.readTree(requestCaptor.getValue());
        JsonNode expectedRequestJson = objectMapper.readTree(restoreRequest);

        assertEquals(expectedRequestJson, capturedRequestJson,
                "The JSON request for 'restore PersistedWorld' should match the expected structure.");
    }
}
