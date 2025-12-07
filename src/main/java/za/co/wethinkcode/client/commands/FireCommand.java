package za.co.wethinkcode.client.commands;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.domain.model.Direction;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.utils.ShootingValidator;
import za.co.wethinkcode.domain.world.World;

/**
 * A command that allows the robot to fire a gun in its current direction.
 * Calculates firing range based on remaining shots and checks for targets along the path.
 */

public class FireCommand implements Command {
    private final World world;
    private final Robot robot;
    private final int shotDistance;

    /**
     * Constructs a {@code FireCommand}.
     *
     * @param world the world in which the robot operates
     * @param robot the robot executing the command
     */

    public FireCommand(World world, Robot robot) {
        this.world = world;
        this.robot = robot;
        this.shotDistance = calculateShotDistance(robot.getShots());
    }

    /**
     * Executes the fire command.
     * Decreases shot count, checks for hits, and returns a result.
     *
     * @return a JSON string representing the result of the command
     */

    @Override
    public String execute() {
        if (robot.getShots() <= 0) {
            return createErrorResponse("No shots available");
        }

        robot.setShots(robot.getShots() - 1);

        if (shotDistance == 0) {
            return createErrorResponse("Gun not configured for firing");
        }

        Robot hitRobot = checkForHit();
        return hitRobot != null ? createHitResponse(hitRobot) : createMissResponse();
    }

    /**
     * Checks if the fired shot hits any robot within the firing range.
     * Iterates through each position in the firing path and stops at obstacles.
     *
     * @return the Robot that was hit, or null if no hit occurred
     */
    protected Robot checkForHit() {
        Position currentPos = robot.getPosition();
        Direction direction = robot.getDirection();

        for (int step = 1; step <= shotDistance; step++) {
            Position checkPos = calculatePositionInDirection(currentPos, direction, step);

            if (ShootingValidator.isBlocked(checkPos, world)) {
                return null;
            }

            // Check for robots in this position
            for (Robot other : world.getRobots()) {
                if (!other.equals(robot) && other.getPosition().equals(checkPos)) {
                    return other;
                }
            }
        }
        return null;
    }


    /**
     * Calculates a new position by moving a specified number of steps in a direction.
     *
     * @param start the starting position
     * @param direction the direction to move
     * @param steps the number of steps to move
     * @return the new position after moving
     */
    private Position calculatePositionInDirection(Position start, Direction direction, int steps) {
        int newX = start.getX();
        int newY = start.getY();

        switch (direction) {
            case NORTH: newY -= steps; break;
            case EAST: newX += steps; break;
            case SOUTH: newY += steps; break;
            case WEST: newX -= steps; break;
        }

        return new Position(newX, newY);
    }

    /**
     * Creates a JSON response when a shot successfully hits a robot.
     * Updates the hit robot's state and includes hit details.
     *
     * @param hitRobot the robot that was hit
     * @return JSON string containing hit response data
     */
    private String createHitResponse(Robot hitRobot) {
        hitRobot.takeHit();

        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Hit");
        data.addProperty("distance", calculateDistance(robot.getPosition(), hitRobot.getPosition()));
        data.addProperty("robot", hitRobot.getName());
        data.add("state", createStateJson(hitRobot));
        response.add("data", data);

        JsonObject state = new JsonObject();
        state.addProperty("shots", robot.getShots());
        response.add("state", state);

        return response.toString();
    }

    /**
     * Creates a JSON object representing a robot's current state.
     *
     * @param robot the robot whose state to serialize
     * @return JsonObject containing position, direction, shields, shots, and status
     */
    private JsonObject createStateJson(Robot robot) {
        JsonObject state = new JsonObject();
        state.add("position", new Gson().toJsonTree(
                new int[]{robot.getPosition().getX(), robot.getPosition().getY()}));
        state.addProperty("direction", robot.getDirection().name());
        state.addProperty("shields", robot.getShields());
        state.addProperty("shots", robot.getShots());
        state.addProperty("status", robot.getStatus().name());
        return state;
    }

    /**
     * Creates a JSON response when a shot misses all targets.
     *
     * @return JSON string indicating the shot missed
     */
    private String createMissResponse() {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");

        JsonObject data = new JsonObject();
        data.addProperty("message", "Miss");
        response.add("data", data);

        JsonObject state = new JsonObject();
        state.addProperty("shots", robot.getShots());
        response.add("state", state);

        return response.toString();
    }

    /**
     * Calculates Manhattan distance between two positions.
     *
     * @param pos1 first position
     * @param pos2 second position
     * @return the Manhattan distance between the positions
     */
    private int calculateDistance(Position pos1, Position pos2) {
        return Math.abs(pos1.getX() - pos2.getX()) + Math.abs(pos1.getY() - pos2.getY());
    }

    /**
     * Creates a JSON error response with the specified message.
     *
     * @param message the error message to include
     * @return JSON string containing the error response
     */
    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        response.addProperty("message", message);
        return response.toString();
    }

    /**
     * Calculates the maximum firing distance based on remaining shots.
     * Distance decreases as shots are consumed.
     *
     * @param shots the number of shots remaining
     * @return the maximum firing distance
     */
    private int calculateShotDistance(int shots) {
        if (shots <= 0) return 0;
        if (shots >= 5) return 1;
        return 6 - shots;
    }

    /**
     * Returns the name of the command.
     *
     * @return the string {@code "fire"}
     */

    @Override
    public String getName() { return "fire"; }

    /**
     * Returns a human-readable description of the command.
     *
     * @return a string describing the fire action
     */

    @Override
    public String display() { return "FIRE " + robot.getName(); }
}