package za.co.wethinkcode.client.commands;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import za.co.wethinkcode.domain.commands.Command;
import za.co.wethinkcode.domain.model.Direction;
import za.co.wethinkcode.domain.model.Position;
import za.co.wethinkcode.domain.model.Robot;
import za.co.wethinkcode.domain.utils.MovementValidator;
import za.co.wethinkcode.domain.world.World;
import za.co.wethinkcode.domain.world.obstacles.Mine;


/**
 * Command to place a mine in the world.
 * Follows these rules:
 * - Robot enters SETMINE status (temporarily unable to move, shields disabled)
 * - Places mine at current position
 * - Moves forward one step automatically
 * - If forward blocked, robot steps on its own mine (-3 shields)
 */
public class MineCommand implements Command {

    private final World world;
    private final Robot robot;

    public MineCommand(World world, Robot robot) {
        this.world = world;
        this.robot = robot;
    }

    @Override
    public String execute() {
        JsonObject response = new JsonObject();

        // ---- Check if robot can place a mine ----
        if (robot.getShots() > 0) { // robots with guns cannot place mines
            response.addProperty("result", "ERROR");
            response.addProperty("message", "Robot cannot place mines because it has a gun");
            return response.toString();
        }

        // ---- Place mine at current position ----
        Mine mine = new Mine(robot.getPosition().getX(), robot.getPosition().getY());
        world.addMine(mine);

        // ---- Move robot forward automatically ----
        Position next = stepForward(robot.getPosition(), robot.getDirection());

        if (MovementValidator.isBlocked(next, robot, world)) {
            // Robot hits its own mine if forward blocked
            robot.takeHit(); // default takeHit() reduces shields by 1
            robot.takeHit(); // hit 2
            robot.takeHit(); // hit 3
        } else {
            // Move to next position safely
            robot.setPosition(next);
        }

        // ---- Restore shields and status ----
        robot.setShields(world.getMaxShieldStrength());
        robot.setStatus(Robot.Status.NORMAL);

        // ---- Build JSON response ----
        response.addProperty("result", "OK");
        JsonObject data = new JsonObject();
        data.addProperty("message", "Done");
        response.add("data", data);

        response.add("state", new StateCommand(robot).toJson());
        return new Gson().toJson(response);
    }

    private Position stepForward(Position pos, Direction dir) {
        return switch (dir) {
            case NORTH -> new Position(pos.getX(), pos.getY() - 1);
            case EAST  -> new Position(pos.getX() + 1, pos.getY());
            case SOUTH -> new Position(pos.getX(), pos.getY() + 1);
            case WEST  -> new Position(pos.getX() - 1, pos.getY());
        };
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
