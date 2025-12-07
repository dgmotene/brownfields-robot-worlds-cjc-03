package za.co.wethinkcode.client.utils;

/**
 * A record that represents a validated user command input.
 * Ensures the command string is not null or blank upon creation.
 *
 * @param value the user command text, must not be null or blank
 * @throws IllegalArgumentException if the value is null or blank
 */
public record UserCommand(String value) {
    public UserCommand {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Command cannot be empty.");
    }
}
