package za.co.wethinkcode.domain.utils;

/**
 * A record that represents a validated text label.
 * Ensures the label string is not null or blank upon creation.
 *
 * @param value the label text, must not be null or blank
 * @throws IllegalArgumentException if the value is null or blank
 */
public record Label(String value) {
    public Label {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Label cannot be empty.");
        }
    }
}