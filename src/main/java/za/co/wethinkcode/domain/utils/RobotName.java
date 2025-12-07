package za.co.wethinkcode.domain.utils;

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
