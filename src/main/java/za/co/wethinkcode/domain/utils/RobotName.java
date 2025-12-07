package za.co.wethinkcode.domain.utils;

/**
 * A record that represents a validated robot name.
 * Ensures the robot name is not null, blank, or contains spaces upon creation.
 *
 * @param value the robot name, must not be null, blank, or contain spaces
 * @throws IllegalArgumentException if the value is null, blank, or contains spaces
 */
public record RobotName(String value) {
    public RobotName {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Robot name cannot be empty");
        if (value.contains(" "))
            throw new IllegalArgumentException("Robot name cannot contain spaces");
    }

    @Override
    public String toString() {
        return value;
    }
}
