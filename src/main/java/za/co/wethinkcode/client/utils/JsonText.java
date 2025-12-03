package za.co.wethinkcode.client.utils;

public record JsonText(String value) {
    public JsonText {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("JSON cannot be empty.");
        }
    }
}
