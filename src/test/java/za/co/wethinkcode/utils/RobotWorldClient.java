package za.co.wethinkcode.utils;

import com.fasterxml.jackson.databind.JsonNode;

public interface RobotWorldClient {
    void connect(String ipAddress, int port);
    boolean isConnected();
    JsonNode sendRequest(String request);
    void disconnect();
}
