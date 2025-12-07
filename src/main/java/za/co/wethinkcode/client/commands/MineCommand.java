package za.co.wethinkcode.client.commands;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.obstacles.Mine;

/**
 * A command that allows the robot to place a mine at its current position.
 * The robot must not have a gun to place mines. After placing the mine,
 * the robot automatically moves forward one step.
 */

public class MineCommand implements Command {

    private final World world;
    private final Robot robot;

    public MineCommand(World world, Robot robot) {
        this.world = world;
        this.robot = robot;
    }

    /**
     * Executes the mine command.
     * Places a mine at the current position if the robot has no gun,
     * then moves the robot forward one step. Shields are temporarily
     * set to 0 during mine placement and restored if movement succeeds.
     *
     * @return a JSON string representing the result of the command
     */
    @Override
    public String execute() {
        // ---- Check if robot can place a mine ----
        if (robot.getShots() > 0) {
            return createErrorResponse("cannot place mines, robot has a gun");
        }

        // ---- Set shields to 0 and status to SETMINE ----
        robot.setShields(0);
        robot.setStatus(Robot.Status.SETMINE);

        // ---- Place mine at current position ----
        Mine mine = new Mine(robot.getPosition().getX(), robot.getPosition().getY());
        world.addMine(mine);

        // ---- Move robot forward using ForwardCommand ----
        ForwardCommand forward = new ForwardCommand(world, robot, 1);
        String forwardResponse = forward.execute();

        // ---- Only restore shields if robot moved safely ----
        // Check forwardResponse for "Done" message
        if (forwardResponse.contains("\"message\":\"Done\"")) {
            robot.setShields(world.getMaxShieldStrength());
        }

        // ---- Restore status ----
        robot.setStatus(Robot.Status.NORMAL);

        // ---- Return final response ----
        return createSuccessResponse("Done");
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
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    /**
     * Creates a JSON success response with the specified message.
     *
     * @param message the success message to include
     * @return JSON string containing the success response
     */
    private String createSuccessResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    /**
     * Returns the name of the command.
     *
     * @return the string {@code "mine"}
     */
    @Override
    public String getName() {
        return "mine";
    }

    /**
     * Returns a human-readable description of the command.
     *
     * @return a string describing the mine placement action
     */
    @Override
    public String display() {
        return "Place a mine and move forward";
    }
}