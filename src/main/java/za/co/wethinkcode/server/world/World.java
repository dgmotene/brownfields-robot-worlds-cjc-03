package za.co.wethinkcode.server.world;

import za.co.wethinkcode.server.model.Direction;
import za.co.wethinkcode.server.model.Position;
import za.co.wethinkcode.server.model.Robot;

import java.util.*;
import java.util.stream.IntStream;
import java.util.List;
import java.util.ArrayList;

import za.co.wethinkcode.server.utils.Area;
import za.co.wethinkcode.server.world.obstacles.Lake;
import za.co.wethinkcode.server.world.obstacles.Mountain;
import za.co.wethinkcode.server.world.obstacles.Obstacle;
import za.co.wethinkcode.server.world.obstacles.Pit;

/**
 * Represents the game world with a fixed size, obstacles, and robots.
 * Manages world boundaries, obstacle generation, robot tracking, and
 * visibility.
 */
public class World {
    private String name;
    private final int width;
    private final int height;
    private final int visibilityRange;
    private final int maxShieldStrength;
    private final int reloadTime;
    private final int repairTime;
    private final int maxShots;
    private final List<Obstacle> obstacles;
    private final List<Robot> robots;
    private final Random random = new Random();

    public World(WorldConfig worldConfig) {
        this.name = worldConfig.getName();
        this.width = worldConfig.getWidth();
        this.height = worldConfig.getHeight();
        this.visibilityRange = worldConfig.getVisibilityRange();
        this.maxShieldStrength = worldConfig.getMaxShieldStrength();
        this.obstacles = new ArrayList<>();
        this.robots = new ArrayList<>();
        this.reloadTime = worldConfig.getReloadTime();
        this.repairTime = worldConfig.getRepairTime();
        this.maxShots = worldConfig.getMaxShots();

        generateObstacles(worldConfig.getNumMountains(), worldConfig.getNumLakes(), worldConfig.getNumPits());

        // Add obstacles from WorldConfig
        for (String obstacle : worldConfig.getObstacles()) {
            String[] coords = obstacle.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            obstacles.add(new Lake(x, y, 1, 1)); // Default to Mountain for simplicity
        }
    }

    private int id;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public World(int width, int height) {
        this.width = width;
        this.height = height;

        // default values because DB does not store these yet
        this.visibilityRange = 10;
        this.maxShieldStrength = 5;
        this.reloadTime = 5;
        this.repairTime = 5;
        this.maxShots = 10;

        this.obstacles = new ArrayList<>();
        this.robots = new ArrayList<>();
    }


    private void generateObstacles(int mountains, int lakes, int pits) {// generates each obs
        Set<Position> occupiedPositions = new HashSet<>();

        // Generate mountains
        for (int i = 0; i < mountains; i++) {
            obstacles.add(createRandomObstacle("mountain", occupiedPositions));
        }

        // Generate lakes
        for (int i = 0; i < lakes; i++) {
            obstacles.add(createRandomObstacle("lake", occupiedPositions));
        }

        // Generate pits
        for (int i = 0; i < pits; i++) {
            obstacles.add(createRandomObstacle("pit", occupiedPositions));
        }
    }

    private Obstacle createRandomObstacle(String type, Set<Position> occupied) {
        int maxAttempts = 100;
        int attempts = 0;

        while (attempts < maxAttempts) {
            attempts++;
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int sizeX = 1 + random.nextInt(3);
            int sizeY = 1 + random.nextInt(3);
            Area area = new Area(x, y, sizeX, sizeY);

            // Check if obstacle fits within bounds
            if (x + sizeX > width || y + sizeY > height)
                continue;
            if (!isAreaAvailable(area, occupied))
                continue;

            markOccupied(area, occupied);

            return switch (type) {
                case "mountain" -> new Mountain(x, y, sizeX, sizeY);
                case "lake" -> new Lake(x, y, sizeX, sizeY);
                case "pit" -> new Pit(x, y, sizeX, sizeY);
                default -> null;
            };
        }
        return null;
    }

    /**
     * Checks if all positions within the given area are available (not occupied).
     *
     * @param area     the rectangular area to check
     * @param occupied the set of positions that are already occupied
     * @return true if all positions in the area are free, false otherwise
     */
    private boolean isAreaAvailable(Area area, Set<Position> occupied) {
        return IntStream.range(0, area.getSizeX())
                .noneMatch(dx -> IntStream.range(0, area.getSizeY())
                        .anyMatch(dy -> occupied.contains(new Position(area.getX() + dx, area.getY() + dy))));
    }

    /**
     * Marks all positions within the given area as occupied by adding them to the
     * set.
     *
     * @param area     the rectangular area to mark
     * @param occupied the set of positions that are already occupied
     */
    private void markOccupied(Area area, Set<Position> occupied) {
        IntStream.range(0, area.getSizeX())
                .forEach(dx -> IntStream.range(0, area.getSizeY())
                        .forEach(dy -> occupied.add(new Position(area.getX() + dx, area.getY() + dy))));
    }

    /**
     * Checks if a given position is within the world's boundaries.
     *
     * @param position The position to check.
     * @return True if the position is inside the world bounds; false otherwise.
     */
    public boolean isPositionValid(Position position) {
        int halfWidth = width / 2;
        int halfHeight = height / 2;

        return position.getX() >= -halfWidth && position.getX() <= halfWidth &&
                position.getY() >= -halfHeight && position.getY() <= halfHeight;
    }

    /**
     * Checks if a position is blocked by any obstacle.
     *
     * @param position The position to check.
     * @return True if blocked by an obstacle; false otherwise.
     */
    public boolean isPositionBlocked(Position position) {//
        for (Obstacle obstacle : obstacles) {
            if (obstacle.blocksPosition(position.getX(), position.getY())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a list of obstacles visible to a given robot based on its position
     * and direction.
     *
     * @param robot The robot whose visibility is checked.
     * @return List of visible obstacles.
     */
    public List<Obstacle> getVisibleObstacles(Robot robot) {
        List<Obstacle> visible = new ArrayList<>();
        Position robotPos = robot.getPosition();

        for (Obstacle obstacle : obstacles) {
            if (isObstacleVisible(obstacle, robotPos, robot.getDirection())) {
                visible.add(obstacle);
            }
        }
        return visible;
    }

    private boolean isObstacleVisible(Obstacle obstacle, Position robotPos, Direction facing) {
        int dx = obstacle.getX() - robotPos.getX();
        int dy = obstacle.getY() - robotPos.getY();

        // Calculate Manhattan distance
        int distance = Math.abs(dx) + Math.abs(dy);
        if (distance > visibilityRange)
            return false;

        // Check if in field of view (simplified)
        return switch (facing) {
            case NORTH -> isInNorthView(dx, dy);
            case EAST -> isInEastView(dx, dy);
            case SOUTH -> isInSouthView(dx, dy);
            case WEST -> isInWestView(dx, dy);
            default -> false;
        };
    }

    private boolean isInNorthView(int dx, int dy) {
        return dy >= 0 && Math.abs(dx) <= dy;
    }

    private boolean isInEastView(int dx, int dy) {
        return dx >= 0 && Math.abs(dy) <= dx;
    }

    private boolean isInSouthView(int dx, int dy) {
        return dy <= 0 && Math.abs(dx) <= -dy;
    }

    private boolean isInWestView(int dx, int dy) {
        return dx <= 0 && Math.abs(dy) <= -dx;
    }

    /**
     * Adds a robot to the world.
     *
     * @param robot The robot to add.
     */
    public synchronized void addRobot(Robot robot) {
        robots.add(robot);
    }

    /**
     * Removes a robot from the world.
     *
     * @param robot The robot to remove.
     */
    public synchronized void removeRobot(Robot robot) {
        robots.remove(robot);
    }

    /**
     * Returns a copy of the list of robots currently in the world.
     *
     * @return List of robots.
     */
    public synchronized List<Robot> getRobots() {
        return new ArrayList<>(robots);
    }

    /**
     * Finds and returns a robot by name (case-insensitive).
     *
     * @param name The name of the robot.
     * @return The robot if found; null otherwise.
     */
    public synchronized Robot getRobotByName(String name) {
        for (Robot robot : robots) {
            if (robot.getName().equalsIgnoreCase(name)) {
                return robot;
            }
        }
        return null;
    }

    /**
     * Returns the world's width.
     *
     * @return Width in units.
     */
    public int getWidth() {
        return width;  // keep as-is (2)
    }
    /**
     * Returns the world's height.
     *
     * @return Height in units.
     */
    public int getHeight() {
        return height; // keep as-is (2)
    }

    /**
     * Returns the list of obstacles present in the world.
     *
     * @return List of obstacles.
     */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /**
     * Returns the visibility range for robots in the world.
     *
     * @return Visibility range in units.
     */
    public int getVisibilityRange() {
        return visibilityRange;
    }

    /**
     * Returns the maximum shield strength allowed for robots.
     *
     * @return Maximum shield strength.
     */
    public int getMaxShieldStrength() {
        return maxShieldStrength;
    }

    public void addObstacle(Pit Pit) {
    }

    public void addObstacle(Lake Lake) {
    }

    public void addObstacle(Mountain mountain) {
    }

    /**
     * Returns the reload time for robot weapons.
     *
     * @return Reload time in ticks.
     */
    public int getReloadTime() {
        return reloadTime;
    }

    /**
     * Returns the maximum number of shots a robot can fire before reloading.
     *
     * @return Maximum shots.
     */
    public int getMaxShots() {
        return maxShots;
    }

    /**
     * Returns the repair time for robots.
     *
     * @return Repair time in ticks.
     */
    public int getRepairTime() {
        return repairTime;
    }
}