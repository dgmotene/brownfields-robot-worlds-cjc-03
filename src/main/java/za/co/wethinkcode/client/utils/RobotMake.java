package za.co.wethinkcode.client.utils;

public record RobotMake(String value) {
    public RobotMake {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Invalid robot make");
    }
}