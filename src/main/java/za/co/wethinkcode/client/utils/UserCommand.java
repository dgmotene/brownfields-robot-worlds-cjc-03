package za.co.wethinkcode.client.utils;

public record UserCommand(String value) {
    public UserCommand {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Command cannot be empty.");
    }
}
