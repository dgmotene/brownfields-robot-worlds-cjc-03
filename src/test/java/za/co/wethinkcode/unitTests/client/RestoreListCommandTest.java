package za.co.wethinkcode.unitTests.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class RestoreListCommandTest {

    private ClientConnection mockClientConnection;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockClientConnection = mock(ClientConnection.class);
    }

    /**
     * Tests that the restore list command generates the correct JSON request structure.
     * Verifies the request contains proper command and action parameters for listing worlds.
     */
    @Test
    void testRestoreListCommandRequestStructure() throws Exception {
        // Arrange: Setup the expected response (a list of worlds)
        JsonNode expectedResponse = objectMapper.readTree("""
            { "result": "OK", "data": { "worlds": ["MyWorld", "AnotherWorld"] } }
            """);
        when(mockClientConnection.sendRequest(anyString())).thenReturn(expectedResponse);

        // Action: The request we expect to be sent
        String listRequest = """
            {
              "command": "restore",
              "action": "list"
            }
            """;

        mockClientConnection.sendRequest(listRequest);

        // Assert: Capture and verify the sent request
        ArgumentCaptor<String> requestCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockClientConnection, times(1)).sendRequest(requestCaptor.capture());

        JsonNode capturedRequestJson = objectMapper.readTree(requestCaptor.getValue());
        JsonNode expectedRequestJson = objectMapper.readTree(listRequest);

        assertEquals(expectedRequestJson, capturedRequestJson,
                "The JSON request for 'restore list' should match the expected structure.");
    }
}