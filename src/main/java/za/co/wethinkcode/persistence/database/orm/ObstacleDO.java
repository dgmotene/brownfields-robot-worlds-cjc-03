package za.co.wethinkcode.persistence.database.orm;

import net.lemnik.eodsql.ResultColumn;

public class ObstacleDO {
    @ResultColumn("x") public int x;
    @ResultColumn("y") public int y;
    @ResultColumn("width") public int width;
    @ResultColumn("height") public int height;
    @ResultColumn("type") public String type;  // e.g., "Pit", "Mine", "Lake", "Mountain"

    public ObstacleDO() {}
}