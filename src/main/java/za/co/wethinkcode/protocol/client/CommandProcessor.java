package za.co.wethinkcode.protocol.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.client.Play;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Parses and validates client string commands and converts them to JSON
 * commands to be sent to the server.
 * Works in coordination with the Play class to ensure correct robot context.
 */
public class CommandProcessor {
    @SuppressWarnings("unused")
    private final Play play;

    private final Gson gson = new Gson();
    private String selectedMake;
    private String robotName;

    // Map to dispatch commands dynamically
    private final Map<String, Function<String[], String>> commandMap = new HashMap<>();

    /**
     * Constructs a CommandProcessor linked to the main game Play instance.
     *
     * @param play the Play object managing the game session
     */
    public CommandProcessor(Play play) {
        this.play = play;
        initializeCommandMap();
    }

    private void initializeCommandMap() {
        commandMap.put("launch", this::processLaunchCommand);
        commandMap.put("look", this::processLookCommand);
        commandMap.put("state", this::processStateCommand);
        commandMap.put("forward", this::processForwardCommand);
        commandMap.put("back", this::processBackCommand);
        commandMap.put("turn", this::processTurnCommand);
        commandMap.put("fire", this::processFireCommand);
        commandMap.put("reload", this::processReloadCommand);
        commandMap.put("repair", this::processRepairCommand);
    }

    /**
     * Sets the robot make and name expected for command validation.
     *
     * @param make the robot make/model
     * @param name the robot's name
     */
    public void setRobotDetails(String make, String name) {
        this.selectedMake = make;
        this.robotName = name;
    }

    /**
     * Converts a string command input to a JSON command string if valid.
     * Returns an error JSON if invalid or unknown command.
     *
     * @param input the raw command string from the user
     * @return JSON-formatted command string or error response
     */
    public String convertToJsonCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return createErrorResponse("Invalid command format");
        }

        String command = parts[0].toLowerCase();
        Function<String[], String> handler = commandMap.get(command);

        if (handler == null) {
            return createErrorResponse("Unknown command");
        }

        return handler.apply(parts);
    }

    // ------------------------------------------------------------
    //                    Helper Methods
    // ------------------------------------------------------------

    private String validateRobotNameOrError(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("Command requires robot name");
        }
        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }
        return null; // indicates OK
    }

    private Integer parseIntOrNull(String token) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String buildSimpleCommand(String commandName, String name) {
        JsonObject cmd = new JsonObject();
        cmd.addProperty("command", commandName);
        cmd.addProperty("robot", name);
        cmd.add("arguments", new JsonArray());
        return gson.toJson(cmd);
    }

    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        response.addProperty("message", message);
        return gson.toJson(response);
    }

    // ------------------------------------------------------------
    //                    Command Handlers
    // ------------------------------------------------------------

    private String processLaunchCommand(String[] parts) {
        if (parts.length != 3) {
            return createErrorResponse("Launch requires make and name");
        }

        String make = parts[1];
        String name = parts[2];

        if (!make.equalsIgnoreCase(selectedMake)) {
            return createErrorResponse("Invalid make. You must use: " + selectedMake);
        }
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "launch");
        command.addProperty("robot", name);

        JsonArray args = new JsonArray();
        args.add(make);
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processLookCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;
        return buildSimpleCommand("look", parts[1]);
    }

    private String processStateCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;
        return buildSimpleCommand("state", parts[1]);
    }

    private String processForwardCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;

        String name = parts[1];
        int steps = 1;

        if (parts.length > 2) {
            Integer parsed = parseIntOrNull(parts[2]);
            if (parsed == null) return createErrorResponse("Steps must be a number");
            steps = parsed;
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "forward");
        command.addProperty("robot", name);
        JsonArray args = new JsonArray();
        args.add(steps);
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processBackCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;

        String name = parts[1];
        int steps = 1;

        if (parts.length > 2) {
            Integer parsed = parseIntOrNull(parts[2]);
            if (parsed == null) return createErrorResponse("Steps must be a number");
            steps = parsed;
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "back");
        command.addProperty("robot", name);
        JsonArray args = new JsonArray();
        args.add(steps);
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processTurnCommand(String[] parts) {
        if (parts.length < 3) {
            return createErrorResponse("Turn requires robot name and direction");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        String direction = parts[2].toLowerCase();
        if (!direction.equals("left") && !direction.equals("right")) {
            return createErrorResponse("Direction must be 'left' or 'right'");
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "turn");
        command.addProperty("robot", name);
        JsonArray args = new JsonArray();
        args.add(direction);
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processFireCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;
        return buildSimpleCommand("fire", parts[1]);
    }

    private String processReloadCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;
        return buildSimpleCommand("reload", parts[1]);
    }

    private String processRepairCommand(String[] parts) {
        String err = validateRobotNameOrError(parts);
        if (err != null) return err;
        return buildSimpleCommand("repair", parts[1]);
    }
}
