package za.co.wethinkcode.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import za.co.wethinkcode.client.connection.ClientConnection;

import java.io.IOException;

public class RobotWorldJsonClient implements RobotWorldClient {
    private final ClientConnection connection = new ClientConnection();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void connect(String ipAddress, int port) {
        connection.connect(ipAddress, port);
    }

    @Override
    public boolean isConnected() {
        return connection.isConnected();
    }

    @Override
    public JsonNode sendRequest(String request) {
        connection.send(request);
        String response = connection.receive();

        if (response == null) {
            throw new RuntimeException("No response from server.");
        }

        try {
            return mapper.readTree(response);
        } catch (IOException e) {
            throw  new RuntimeException("Failed to parse JSON response: " + response, e);
        }
    }

    @Override
    public void disconnect() {
        connection.disconnect();
    }
}
