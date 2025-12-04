package za.co.wethinkcode.domain.utils;

/**
 * Represents a rectangular area in a 2D coordinate system.
 * <p>
 * The area is defined by its top-left corner (x, y) and its dimensions
 * along the X and Y axes (sizeX and sizeY). This class provides getters
 * for accessing the position and size of the area.
 */
public class Area {
    private final int x;
    private final int y;
    private final int sizeX;
    private final int sizeY;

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
