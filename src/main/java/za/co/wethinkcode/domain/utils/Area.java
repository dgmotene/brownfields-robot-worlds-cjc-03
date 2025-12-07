package za.co.wethinkcode.domain.utils;

/**
 * Represents a rectangular area defined by position and dimensions.
 * Used for defining boundaries and regions within the robot world.
 */
public class Area {
    private final int x;
    private final int y;
    private final int sizeX;
    private final int sizeY;

    /**
     * Constructs an Area with the specified position and dimensions.
     *
     * @param x the x-coordinate of the area's origin
     * @param y the y-coordinate of the area's origin
     * @param sizeX the width of the area
     * @param sizeY the height of the area
     */
    public Area(int x, int y, int sizeX, int sizeY) {
        this.x = x;
        this.y = y;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getSizeX() {
        return sizeX;
    }

    public int getSizeY() {
        return sizeY;
    }
}
