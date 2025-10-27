package za.co.wethinkcode.protocol.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.client.Play;

import java.util.Map;
import java.util.function.Function;

/**
 * Handles client command parsing and converts commands into JSON to send to the server.
 * Maintains reference to the Play class for robot context.
 */
public class CommandProcessor {
    private final Play play;
    private final Gson gson = new Gson();
    private String selectedMake;
    private String robotName;

    public CommandProcessor(Play play) {
        this.play = play;
    }

    public void setRobotDetails(String make, String name) {
        this.selectedMake = make;
        this.robotName = name;
    }

    /**
     * Converts a string command input to a JSON command string if valid.
     * Returns an error JSON if invalid or unknown command.
     */
    public String convertToJsonCommand(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return createErrorResponse("Empty command");

        String[] parts = trimmed.split(" ");
        String command = parts[0].toLowerCase();

        Map<String, Function<String[], String>> handlers = Map.of(
                "launch", this::handleLaunch,
                "look", args -> handleSimpleCommand("look", args),
                "state", args -> handleSimpleCommand("state", args),
                "fire", args -> handleSimpleCommand("fire", args),
                "reload", args -> handleSimpleCommand("reload", args),
                "repair", args -> handleSimpleCommand("repair", args),
                "forward", args -> handleMove("forward", args),
                "back", args -> handleMove("back", args),
                "turn", this::handleTurn
        );

        try {
            Function<String[], String> handler = handlers.get(command);
            if (handler == null) return createErrorResponse("Unknown command");
            return handler.apply(parts);
        } catch (IllegalArgumentException e) {
            return createErrorResponse(e.getMessage());
        }
    }

    // --------------------- Helper Methods ---------------------

    private String handleLaunch(String[] parts) {
        if (parts.length != 3) throw new IllegalArgumentException("Launch requires make and name");

        String make = parts[1];
        String name = parts[2];

        if (!make.equalsIgnoreCase(selectedMake))
            throw new IllegalArgumentException("Invalid make. You must use: " + selectedMake);
        if (!name.equalsIgnoreCase(robotName))
            throw new IllegalArgumentException("Invalid robot name. You must use: " + robotName);

        JsonObject json = createBaseCommand("launch", name);
        JsonArray args = new JsonArray();
        args.add(make);
        json.add("arguments", args);

        return gson.toJson(json);
    }

    private String handleSimpleCommand(String command, String[] parts) {
        String name = requireRobotName(parts);
        JsonObject json = createBaseCommand(command, name);
        json.add("arguments", new JsonArray());
        return gson.toJson(json);
    }

    private String handleMove(String command, String[] parts) {
        String name = requireRobotName(parts);
        JsonObject json = createBaseCommand(command, name);

        JsonArray args = new JsonArray();
        int steps = 1;
        if (parts.length > 2) {
            try {
                steps = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Steps must be a number");
            }
        }
        args.add(steps);
        json.add("arguments", args);

        return gson.toJson(json);
    }

    private String handleTurn(String[] parts) {
        if (parts.length < 3) throw new IllegalArgumentException("Turn requires robot name and direction");

        String name = requireRobotName(parts);
        String direction = parts[2].toLowerCase();
        if (!direction.equals("left") && !direction.equals("right"))
            throw new IllegalArgumentException("Direction must be 'left' or 'right'");

        JsonObject json = createBaseCommand("turn", name);
        JsonArray args = new JsonArray();
        args.add(direction);
        json.add("arguments", args);

        return gson.toJson(json);
    }

    private String requireRobotName(String[] parts) {
        if (parts.length < 2) throw new IllegalArgumentException("Command requires robot name");

        String name = parts[1];
        if (!name.equalsIgnoreCase(robotName))
            throw new IllegalArgumentException("Invalid robot name. You must use: " + robotName);

        return name;
    }

    private JsonObject createBaseCommand(String command, String robot) {
        JsonObject json = new JsonObject();
        json.addProperty("command", command);
        json.addProperty("robot", robot);
        return json;
    }

    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        response.addProperty("message", message);
        return gson.toJson(response);
    }
}
