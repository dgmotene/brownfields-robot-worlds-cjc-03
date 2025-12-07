package za.co.wethinkcode.client.utils;

/**
 * A record that represents a validated server port number.
 * Ensures the port is within the valid range of 1024-65535 upon creation.
 *
 * @param value the server port number, must be between 1024 and 65535 inclusive
 * @throws IllegalArgumentException if the value is outside the valid port range
 */
public record ServerPort(int value) {
    public ServerPort {
        if (value < 1024 || value > 65535) {
            throw new IllegalArgumentException("Port must be between 1024–65535.");
        }
    }
}