package za.co.wethinkcode.domain.utils;

public record Label(String value) {
    public Label {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Label cannot be empty.");
        }
    }
}