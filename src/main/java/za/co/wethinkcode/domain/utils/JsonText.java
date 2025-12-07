package za.co.wethinkcode.domain.utils;

public record JsonText(String value) {
    public JsonText {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("JSON cannot be empty.");
        }
    }
}
