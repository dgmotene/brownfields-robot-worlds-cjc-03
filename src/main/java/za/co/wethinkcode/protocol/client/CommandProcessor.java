package za.co.wethinkcode.protocol.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.client.Play;

import java.util.Map;
import java.util.function.Function;

/**
 * Parses and validates client string commands and converts them to JSON
 * commands to be sent to the server.
 * Works in coordination with the Play class to ensure correct robot context.
 */

public class CommandProcessor {
    private final Play play;
    private final Gson gson = new Gson();
    private String selectedMake;
    private String robotName;

    /**
     * Constructs a CommandProcessor linked to the main game Play instance.
     *
     * @param play the Play object managing the game session
     */
    public CommandProcessor(Play play) {
        this.play = play;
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
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            return createErrorResponse("Empty command");
        }

        String[] parts = input.trim().split(" ");
        if (parts.length < 1) {
            return createErrorResponse("Invalid command format");
        }

        String command = parts[0].toLowerCase();

        Function<String[], String> handler = commandHandlersMap.get(command);
        if (handler == null) {
            return createErrorResponse("Unknown command");
        }

        return handler.apply(parts);
    }


    private final Map<String, Function<String[], String>> commandHandlersMap = Map.of(
            "launch", this::processLaunchCommand,
            "look", this::processLookCommand,
            "state", this::processStateCommand,
            "forward", this::processForwardCommand,
            "back", this::processBackCommand,
            "turn", this::processTurnCommand,
            "fire", this::processFireCommand,
            "reload", this::processReloadCommand,
            "repair", this::processRepairCommand,
            "mine", this::processMineCommand
    );

    /**
     * Creates a standardized JSON command with validation for robot name and arguments.
     *
     * @param commandName the name of the command
     * @param parts the command parts from user input
     * @param expectedMinArgs minimum number of arguments required
     * @param hasNumericArg whether the command expects a numeric argument
     * @return JSON command string or error response
     */
    private String createCommand(String commandName, String[] parts, int expectedMinArgs, boolean hasNumericArg) {
        if (parts.length < expectedMinArgs) {
            return createErrorResponse(commandName + " requires more arguments");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", commandName);
        command.addProperty("robot", name);

        JsonArray args = new JsonArray();
        if (hasNumericArg) {
            int value = 1;
            if (parts.length > 2) {
                try {
                    value = Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    return createErrorResponse("Argument must be a number");
                }
            }
            args.add(value);
        } else if (parts.length > 2) {
            args.add(parts[2].toLowerCase());
        }

        command.add("arguments", args);
        return gson.toJson(command);
    }

    /**
     * Processes the launch command specifically, validating the make and name.
     *
     * @param parts the command parts from user input
     * @return JSON launch command string or error response
     */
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
        // Shields and shots will be set by server from config
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processLookCommand(String[] parts) {
        return createCommand("look", parts, 2, false);
    }

    private String processStateCommand(String[] parts) {
        return createCommand("state", parts, 2, false);
    }

    private String processForwardCommand(String[] parts) {
        return createCommand("forward", parts, 2, true);
    }

    private String processBackCommand(String[] parts) {
        return createCommand("back", parts, 2, true);
    }

    private String processMineCommand(String[] parts) {
        return createCommand("mine", parts, 2, false);
    }

    private String processTurnCommand(String[] parts) {
        // Special handling because turn requires left/right
        if (parts.length < 3) return createErrorResponse("Turn requires direction");
        if (!parts[2].equalsIgnoreCase("left") && !parts[2].equalsIgnoreCase("right")) {
            return createErrorResponse("Direction must be left or right");
        }
        return createCommand("turn", parts, 3, false);
    }

    private String processFireCommand(String[] parts) {
        return createCommand("fire", parts, 2, false);
    }

    private String processReloadCommand(String[] parts) {
        return createCommand("reload", parts, 2, false);
    }

    private String processRepairCommand(String[] parts) {
        return createCommand("repair", parts, 2, false);
    }

    /**
     * Creates an error response JSON string.
     *
     * @param message the error message
     * @return JSON error response string
     */
    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        response.addProperty("message", message);
        return gson.toJson(response);
    }
}