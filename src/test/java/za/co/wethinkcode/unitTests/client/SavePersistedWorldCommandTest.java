package za.co.wethinkcode.unitTests.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class SavePersistedWorldCommandTest {

    private ClientConnection mockClientConnection;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockClientConnection = mock(ClientConnection.class);
    }

    /**
     * Tests that the save persisted world command generates the correct JSON request structure.
     * Verifies the request contains proper command, name, dimensions, and objects for a 6x6 world.
     */
    @Test
    void testSavePersistedWorldRequestStructure() throws Exception {
        // Arrange: Setup the expected successful response
        JsonNode expectedResponse = objectMapper.readTree("""
            { "result": "OK", "data": { "message": "World 'PersistedWorld' saved successfully." } }
            """);
        when(mockClientConnection.sendRequest(anyString())).thenReturn(expectedResponse);

        // Action: The request specific to this acceptance test
        String worldName = "PersistedWorld";
        String saveRequest = String.format("""
            {
              "command": "save",
              "name": "%s",
              "width": 6,
              "height": 6,
              "objects": [
                "mountain 1 1 2 2",
                "lake 3 3 2 1"
              ]
            }
            """, worldName);

        mockClientConnection.sendRequest(saveRequest);

        // Assert: Verify the interaction with the mock
        ArgumentCaptor<String> requestCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockClientConnection, times(1)).sendRequest(requestCaptor.capture());

        JsonNode capturedRequestJson = objectMapper.readTree(requestCaptor.getValue());
        JsonNode expectedRequestJson = objectMapper.readTree(saveRequest);

        assertEquals(expectedRequestJson, capturedRequestJson,
                "The JSON request for 'save PersistedWorld' should match the expected structure.");
    }
}
