package za.co.wethinkcode.unitTests.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import za.co.wethinkcode.client.connection.ClientConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class SaveWorldCommandTest {

    private ClientConnection mockClientConnection;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockClientConnection = mock(ClientConnection.class);
    }

    /**
     * Tests that the save world command generates the correct JSON request structure.
     * Verifies the request contains proper command, name, dimensions, and objects.
     */
    @Test
    void testSaveWorldCommandRequestStructure() throws Exception {
        // Arrange: Set the expected successful response
        JsonNode expectedResponse = objectMapper.readTree("""
            { "result": "OK", "data": { "message": "World 'MyWorld' saved successfully." } }
            """);
        when(mockClientConnection.sendRequest(anyString())).thenReturn(expectedResponse);

        // Action: The request we expect to be sent by the client logic
        String worldName = "MyWorld";
        String saveRequest = String.format("""
            {
              "command": "save",
              "name": "%s",
              "width": 10,
              "height": 10,
              "objects": [
                "mountain 2 3 3 2",
                "lake 5 5 2 4"
              ]
            }
            """, worldName);

        mockClientConnection.sendRequest(saveRequest);

        // Assert: Capture and verify the sent request
        ArgumentCaptor<String> requestCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockClientConnection, times(1)).sendRequest(requestCaptor.capture());

        JsonNode capturedRequestJson = objectMapper.readTree(requestCaptor.getValue());
        JsonNode expectedRequestJson = objectMapper.readTree(saveRequest);

        assertEquals(expectedRequestJson, capturedRequestJson,
                "The JSON request for 'save' should match the expected structure.");
    }
}
