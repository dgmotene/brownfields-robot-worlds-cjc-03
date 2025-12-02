package za.co.wethinkcode.domain.world.obstacles;

/**
 * Represents an explosive mine in the world.
 * A mine does not block visibility, but it destroys any robot
 * that steps onto its exact position.
 */
public class Mine extends Obstacle {

    /**
     * Creates a Mine at the given coordinates.
     * Mines are typically 1x1 in size unless specified otherwise.
     */
    public Mine(int x, int y) {
        super(x, y, 1, 1);
    }

    /**
     * Creates a Mine with a custom size, if desired.
     */
    public Mine(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    /**
     * Mines do not block visibility.
     */
    @Override
    public boolean blocksVisibility() {
        return false;
    }

    /**
     * Returns the type of this obstacle.
     */
    @Override
    public String getType() {
        return "Mine";
    }

    /**
     * Indicates that stepping on this obstacle is fatal.
     */
    @Override
    public boolean isDeadly() {
        return true;
    }
}
