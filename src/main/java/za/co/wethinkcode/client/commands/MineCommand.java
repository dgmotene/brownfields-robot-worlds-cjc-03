package za.co.wethinkcode.client.commands;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.obstacles.Mine;

public class MineCommand implements Command {

    private final World world;
    private final Robot robot;

    public MineCommand(World world, Robot robot) {
        this.world = world;
        this.robot = robot;
    }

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

    private String createErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "ERROR");
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    private String createSuccessResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("result", "OK");
        JsonObject data = new JsonObject();
        data.addProperty("message", message);
        response.add("data", data);
        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    @Override
    public String getName() {
        return "mine";
    }

    @Override
    public String display() {
        return "Place a mine and move forward";
    }
}