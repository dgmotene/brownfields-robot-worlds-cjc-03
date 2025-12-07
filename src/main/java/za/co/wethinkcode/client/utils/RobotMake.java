package za.co.wethinkcode.client.utils;

/**
 * A record that represents a validated robot make/model.
 * Ensures the robot make string is not null or blank upon creation.
 *
 * @param value the robot make/model name, must not be null or blank
 * @throws IllegalArgumentException if the value is null or blank
 */
public record RobotMake(String value) {
    public RobotMake {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Invalid robot make");
    }
}