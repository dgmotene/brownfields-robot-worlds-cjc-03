package za.co.wethinkcode.client.utils;

/**
 * A record that represents a validated server IP address.
 * Ensures the IP address string is not null or blank upon creation.
 *
 * @param value the server IP address, must not be null or blank
 * @throws IllegalArgumentException if the value is null or blank
 */
public record ServerIp(String value) {
    public ServerIp {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("IP cannot be empty.");
        }
    }
}