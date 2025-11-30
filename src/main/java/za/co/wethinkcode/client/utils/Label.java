package za.co.wethinkcode.client.utils;

public record Label(String value) {
    public Label {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Label cannot be empty.");
        }
    }
}