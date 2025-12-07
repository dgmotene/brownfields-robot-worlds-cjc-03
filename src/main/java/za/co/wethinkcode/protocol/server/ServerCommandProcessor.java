package za.co.wethinkcode.protocol.server;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.client.commands.StateCommand;

import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.utils.PositionFinder;
import za.co.wethinkcode.domain.utils.VisionFinder;
import za.co.wethinkcode.domain.world.World;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * The ServerCommandProcessor class handles all incoming commands on the server side.
 * It processes messages from clients, interprets robot and world-related commands, and
 * uses a CommandFactory to create and execute the appropriate actions in the game world.
 */
public class ServerCommandProcessor {
    private final World world;
    private final Gson gson = new Gson();
    private final CommandFactory commandFactory;
    // Name of the robot associated with this processor's client (if any)
//    private String associatedRobotName = null;
    // ServerCommandProcessor.java
    private final Set<String> associatedRobotNames = new HashSet<>();

    /**
     * Creates a new ServerCommandProcessor instance to handle robot and world commands.
     *
     * @param world the game world in which robots operate
     */
    public ServerCommandProcessor(World world) {
        this.world = world;
        this.commandFactory = new CommandFactory(world);
    }

    /**
     * Processes a JSON message from the client and executes the appropriate command.
     */
    public String processMessage(String message) {
        try {
            JsonObject request = gson.fromJson(message, JsonObject.class);

            if (!request.has("command")) {
                return createErrorResponse("Missing command");
            }

            String command = request.get("command").getAsString().toLowerCase();

            // Server administration commands
            return switch (command) {
                case "dump" -> commandFactory.createDumpCommand().execute();
                case "robots" -> commandFactory.createRobotsCommand().execute();
                default ->

                    // Robot operation commands
                        processRobotCommand(request);

            };

        } catch (JsonSyntaxException e) {
            return createErrorResponse("Invalid JSON format");
        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

//    /**
//     * Returns the robot name associated with this processor's client, or null if none.
//     */
//    public String getAssociatedRobotName() {
//        return associatedRobotName;
//    }

    private final Map<String, BiFunction<String, JsonObject, String>> commandHandlers = Map.ofEntries(
            Map.entry("launch", this::processLaunchCommand),
            Map.entry("look", (name, req) -> processLookCommand(name)),
            Map.entry("state", (name, req) -> processStateCommand(name)),
            Map.entry("forward", this::processForwardCommand),
            Map.entry("back", this::processBackCommand),
            Map.entry("turn", this::processTurnCommand),
            Map.entry("fire", (name, req) -> processFireCommand(name)),
            Map.entry("reload", (name, req) -> processReloadCommand(name)),
            Map.entry("repair", (name, req) -> processRepairCommand(name)),
            Map.entry("mine", (name, req) -> processMineCommand(name))
    );

    /**
     * Processes a mine placement command for the specified robot.
     *
     * @param robotName the name of the robot placing the mine
     * @return JSON response indicating success or failure
     */
    private String processMineCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        Command command = commandFactory.createMineCommand(robot);
        return command.execute();
    }

    /**
     * Routes robot-specific commands to their appropriate handlers.
     *
     * @param request the JSON request object containing command details
     * @return JSON response from the command handler
     */
    private String processRobotCommand(JsonObject request) {
        String robotName = request.get("robot").getAsString();
        Robot robot = world.getRobotByName(robotName);

        if (robot != null && robot.getStatus() == Robot.Status.DEAD) {
            return createErrorResponse("Robot is DEAD and cannot execute commands");
        }

        String command = request.get("command").getAsString();

        BiFunction<String, JsonObject, String> handler = commandHandlers.get(command);
        if (handler == null) {
            return createErrorResponse("Unsupported command: " + command);
        }

        return handler.apply(robotName, request);
    }

    /**
     * Processes a robot launch command, creating and adding a new robot to the world.
     *
     * @param robotName the name of the robot to launch
     * @param request the JSON request containing launch parameters
     * @return JSON response indicating launch success or failure
     */
    private String processLaunchCommand(String robotName, JsonObject request) {
        try {
            if (!request.has("arguments")) {
                return createErrorResponse("Launch requires arguments: [make]");
            }

            JsonArray args = request.getAsJsonArray("arguments");
            if (args.isEmpty()) {
                return createErrorResponse("Launch requires make");
            }

            String make = args.get(0).getAsString();

            // Get values from world config
            int shields = world.getMaxShieldStrength();
            int shots = world.getMaxShots();

            // Check if robot exists
            if (world.getRobotByName(robotName) != null) {
                return createErrorResponse("Too many of you in this world");
            }

            Position pos = new PositionFinder(world).findRandomOpenPosition();
            if (pos == null) {
                return createErrorResponse("No more space in this world");
            }

            Robot robot = new Robot(robotName, pos);
            robot.setMake(make);
            robot.setShields(shields);
            robot.setShots(shots);
            world.addRobot(robot);
            this.associatedRobotNames.add(robotName);


            return createSuccessResponse(robot);
        } catch (Exception e) {
            return createErrorResponse("Invalid launch parameters: " + e.getMessage());
        }
    }

    /**
     * Processes a robot look command, providing vision data about the world.
     *
     * @param robotName the name of the robot performing the look command
     * @return JSON response containing vision data
     */
    private String processLookCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        VisionFinder visionFinder = new VisionFinder(world, robot);
        JsonObject visionData = visionFinder.findInAbsoluteDirections(robot);

        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        response.add("data", visionData);
        response.add("state", new StateCommand(robot).toJson());
        return gson.toJson(response);
    }

    /**
     * Processes a robot state command, providing the robot's current state.
     *
     * @param robotName the name of the robot requesting its state
     * @return JSON response containing the robot's state
     */
    private String processStateCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot does not exist");
        }

        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        response.add("state", new StateCommand(robot).toJson());
        return gson.toJson(response);
    }

    /**
     * Processes movement commands (forward/back) with step validation.
     *
     * @param robotName the name of the robot to move
     * @param request the JSON request containing movement parameters
     * @param type the type of movement ("forward" or "back")
     * @return JSON response indicating movement result
     */
    private String processMovementCommand(String robotName, JsonObject request, String type) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        int steps = 1; // Default step count
        if (request.has("arguments")) {
            JsonArray args = request.getAsJsonArray("arguments");
            if (!args.isEmpty()) {
                steps = args.get(0).getAsInt();
            }
        }

        Command command;
        if (type.equals("forward")) {
            command = commandFactory.createForwardCommand(robot, steps);
        } else if (type.equals("back")) {
            command = commandFactory.createBackCommand(robot, steps);
        } else {
            return createErrorResponse("Unknown movement command: " + type);
        }

        return command.execute();
    }

    /**
     * Processes a forward movement command.
     *
     * @param robotName the name of the robot to move forward
     * @param request the JSON request containing movement parameters
     * @return JSON response indicating movement result
     */
    private String processForwardCommand(String robotName, JsonObject request) {
        return processMovementCommand(robotName, request, "forward");
    }

    /**
     * Processes a back movement command.
     *
     * @param robotName the name of the robot to move back
     * @param request the JSON request containing movement parameters
     * @return JSON response indicating movement result
     */
    private String processBackCommand(String robotName, JsonObject request) {
        return processMovementCommand(robotName, request, "back");
    }

    /**
     * Processes a turn command (left/right).
     *
     * @param robotName the name of the robot to turn
     * @param request the JSON request containing turn parameters
     * @return JSON response indicating turn result
     */
    private String processTurnCommand(String robotName, JsonObject request) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        if (!request.has("arguments")) {
            return createErrorResponse("Turn requires direction argument");
        }

        JsonArray args = request.getAsJsonArray("arguments");
        if (args.isEmpty()) {
            return createErrorResponse("Turn requires direction argument");
        }

        String direction = args.get(0).getAsString().toLowerCase();
        Command command;

        switch (direction) {
            case "left":
                command = commandFactory.createTurnLeftCommand(robot);
                break;
            case "right":
                command = commandFactory.createTurnRightCommand(robot);
                break;
            default:
                return createErrorResponse("Invalid direction. Must be 'left' or 'right'");
        }

        return command.execute();
    }

    /**
     * Processes a fire command for the specified robot.
     *
     * @param robotName the name of the robot firing
     * @return JSON response indicating fire result
     */
    private String processFireCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        Command command = commandFactory.createFireCommand(robot);
        return command.execute();
    }

    /**
     * Processes a reload command for the specified robot.
     *
     * @param robotName the name of the robot reloading
     * @return JSON response indicating reload result
     */
    private String processReloadCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        Command command = commandFactory.createReloadCommand(robot);
        return command.execute();
    }

    /**
     * Processes a repair command for the specified robot.
     *
     * @param robotName the name of the robot repairing
     * @return JSON response indicating repair result
     */
    private String processRepairCommand(String robotName) {
        Robot robot = world.getRobotByName(robotName);
        if (robot == null) {
            return createErrorResponse("Robot not found");
        }

        Command command = commandFactory.createRepairCommand(robot);
        return command.execute();
    }

    /**
     * Creates a success response for a robot command.
     *
     * @param robot the Robot instance
     * @return JSON response indicating success
     */
    private String createSuccessResponse(Robot robot) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.add("position", gson.toJsonTree(new int[]{
                robot.getPosition().getX(),
                robot.getPosition().getY()
        }));

        response.add("data", data);
        response.add("state", new StateCommand(robot).toJson());

        return gson.toJson(response);
    }

    /**
     * Creates an error response JSON string.
     *
     * @param message the error message
     * @return JSON error response string
     */
    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        JsonObject data = new JsonObject();
        response.addProperty("result", "ERROR");
        data.addProperty("message", message);
        response.add("data", data);

        return gson.toJson(response);
    }


    public String getAssociatedRobotName() {
        // For backward compatibility, return first one
        return associatedRobotNames.isEmpty() ? null : associatedRobotNames.iterator().next();
    }

    public Set<String> getAssociatedRobotNames() {  // ← NEW METHOD
        return new HashSet<>(associatedRobotNames);
    }
}