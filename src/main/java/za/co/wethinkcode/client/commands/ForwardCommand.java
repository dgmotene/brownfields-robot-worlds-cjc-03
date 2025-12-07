package za.co.wethinkcode.client.commands;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.domain.utils.MovementValidator;
import za.co.wethinkcode.domain.utils.RobotDestroyedException;
import za.co.wethinkcode.domain.model.Direction;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;


/**
 * A command that moves the robot forward in its current direction.
 * Validates each step and handles obstructions or destruction.
 */

public class ForwardCommand implements Command {
    private final World world;
    private final Robot robot;
    private final int steps;

    /**
     * Constructs a {@code ForwardCommand}.
     *
     * @param world the world in which the robot operates
     * @param robot the robot executing the command
     * @param steps the number of steps to move forward
     */

    public ForwardCommand(World world, Robot robot, int steps) {
        this.world = world;
        this.robot = robot;
        this.steps = steps;
    }

    /**
     * Executes the forward command.
     * Moves the robot step-by-step, checking for obstacles.
     *
     * @return a JSON string representing the result of the command
     */

    @Override
    public String execute() {
        try {
            Position original = robot.getPosition();
            Position current = original;
            Position next;

            int actualStepsMoved = 0;

            for (int i = 0; i < steps; i++) {
                next = getNextForwardPosition(current, robot.getDirection());

                if (MovementValidator.isBlocked(next, robot, world)) {
                    if (actualStepsMoved > 0) {
                        robot.setPosition(current);
                        return createPartialMoveResponse();
                    }
                    return createObstructedResponse(robot.getDirection().toString());
                }

                current = next;
                actualStepsMoved++;
            }

            robot.setPosition(current);
            return actualStepsMoved == steps ? createSuccessResponse() : createPartialMoveResponse();

        } catch (RobotDestroyedException e) {
            return createRobotDestroyedResponse(e.getMessage());
        }
    }


    /**
     * Calculates the next position when moving forward in the given direction.
     *
     * @param position the current position
     * @param direction the direction to move
     * @return the next position after moving one step forward
     * @throws IllegalStateException if the direction is invalid
     */
    private Position getNextForwardPosition(Position position, Direction direction) {
        int x = position.getX();
        int y = position.getY();

        return switch (direction) {
            case NORTH -> new Position(x, y + 1);
            case EAST -> new Position(x + 1, y);
            case SOUTH -> new Position(x, y - 1);
            case WEST -> new Position(x - 1, y);
            default -> throw new IllegalStateException("Invalid direction");
        };
    }

    /**
     * Creates a JSON response when the robot successfully completes all movement steps.
     *
     * @return JSON string indicating successful completion
     */
    private String createSuccessResponse() {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Done");
        response.add("data", data);

        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    /**
     * Creates a JSON response when the robot moves partially but is then obstructed.
     *
     * @return JSON string indicating partial movement due to obstruction
     */
    private String createPartialMoveResponse() {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Obstructed");
        response.add("data", data);

        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    /**
     * Creates a JSON response when the robot cannot move due to immediate obstruction.
     *
     * @param direction the direction that was blocked
     * @return JSON string indicating the robot is at an edge or blocked
     */
    private String createObstructedResponse(String direction) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "At the " + direction + " edge");
        response.add("data", data);

        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    /**
     * Creates a JSON response when the robot is destroyed during movement.
     *
     * @param message the destruction message
     * @return JSON string indicating robot destruction
     */
    private String createRobotDestroyedResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);

        // No state included since robot is destroyed
        return new Gson().toJson(response);
    }

    /**
     * Returns the name of the command.
     *
     * @return the string {@code "forward"}
     */

    @Override
    public String getName() {
        return "forward";
    }

    /**
     * Returns a human-readable description of the command.
     *
     * @return a string describing the forward movement
     */

    @Override
    public String display() {
        return "Move forward " + steps + " steps";
    }
}