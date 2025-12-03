package za.co.wethinkcode.client.utils;

public record ServerIp(String value) {
    public ServerIp {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("IP cannot be empty.");
        }
    }
}