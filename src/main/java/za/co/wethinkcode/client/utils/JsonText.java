package za.co.wethinkcode.client.utils;

/**
 * A record that represents validated JSON text content.
 * Ensures the JSON string is not null or blank upon creation.
 *
 * @param value the JSON string content, must not be null or blank
 * @throws IllegalArgumentException if the value is null or blank
 */
public record JsonText(String value) {
    public JsonText {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("JSON cannot be empty.");
        }
    }
}
