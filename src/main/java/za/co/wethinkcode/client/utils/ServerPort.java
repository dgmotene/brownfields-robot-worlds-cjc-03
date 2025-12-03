package za.co.wethinkcode.client.utils;

public record ServerPort(int value) {
    public ServerPort {
        if (value < 1024 || value > 65535) {
            throw new IllegalArgumentException("Port must be between 1024–65535.");
        }
    }
}