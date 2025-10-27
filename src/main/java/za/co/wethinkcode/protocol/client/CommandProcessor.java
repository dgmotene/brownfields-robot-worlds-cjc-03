package za.co.wethinkcode.protocol.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.client.Play;

import java.util.Map;
import java.util.function.BiFunction;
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

    private final Map<String, Function<String, Function<String[], String>> commandHandlersMap = Map.of(
            "launch", this::processLaunchCommand,
            "look", this::processLookCommand,
            "state", this::processStateCommand,
            "forward", this::processForwardCommand,
            "back", this::processBackCommand,
            "turn", this::processTurnCommand,
            "fire", this::processFireCommand,
            "reload", this::processReloadCommand,
            "repair", this::processRepairCommand
    );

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
        if (parts.length < 2) {
            return createErrorResponse("Look requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject jsonCommand = new JsonObject();
        jsonCommand.addProperty("command", "look");
        jsonCommand.addProperty("robot", name);
        jsonCommand.add("arguments", new JsonArray());

        return gson.toJson(jsonCommand);
    }

    private String processStateCommand(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("State requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject jsonCommand = new JsonObject();
        jsonCommand.addProperty("command", "state");
        jsonCommand.addProperty("robot", name);
        jsonCommand.add("arguments", new JsonArray());

        return gson.toJson(jsonCommand);
    }

    private String processForwardCommand(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("Forward requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "forward");
        command.addProperty("robot", name);

        JsonArray args = new JsonArray();
        if (parts.length > 2) {
            try {
                int steps = Integer.parseInt(parts[2]);
                args.add(steps);
            } catch (NumberFormatException e) {
                return createErrorResponse("Steps must be a number");
            }
        } else {
            args.add(1);
        }
        command.add("arguments", args);

        return gson.toJson(command);
    }

    private String processBackCommand(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("Back requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "back");
        command.addProperty("robot", name);

        JsonArray args = new JsonArray();
        if (parts.length > 2) {
            try {
                int steps = Integer.parseInt(parts[2]);
                args.add(steps);
            } catch (NumberFormatException e) {
                return createErrorResponse("Steps must be a number");
            }
        } else {
            args.add(1);
        }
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
        if (parts.length < 2) {
            return createErrorResponse("Fire requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "fire");
        command.addProperty("robot", name);
        command.add("arguments", new JsonArray());

        return gson.toJson(command);
    }

    private String processReloadCommand(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("Reload requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "reload");
        command.addProperty("robot", name);
        command.add("arguments", new JsonArray());

        return gson.toJson(command);
    }

    private String processRepairCommand(String[] parts) {
        if (parts.length < 2) {
            return createErrorResponse("Repair requires robot name");
        }

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName)) {
            return createErrorResponse("Invalid robot name. You must use: " + robotName);
        }

        JsonObject command = new JsonObject();
        command.addProperty("command", "repair");
        command.addProperty("robot", name);
        command.add("arguments", new JsonArray());

        return gson.toJson(command);
    }

    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        response.addProperty("message", message);
        return gson.toJson(response);
    }
}