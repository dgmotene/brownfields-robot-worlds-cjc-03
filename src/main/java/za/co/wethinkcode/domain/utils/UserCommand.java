package za.co.wethinkcode.domain.utils;

public record UserCommand(String value) {
    public UserCommand {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Command cannot be empty.");
    }
}
