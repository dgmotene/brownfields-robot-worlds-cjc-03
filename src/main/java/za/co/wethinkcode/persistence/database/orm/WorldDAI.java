// src/main/java/za/co/wethinkcode/persistence/database/eodsql/WorldDAI.java

package za.co.wethinkcode.persistence.database.orm;

import net.lemnik.eodsql.BaseQuery;
import net.lemnik.eodsql.Select;
import net.lemnik.eodsql.Update;

import java.sql.SQLException;
import java.util.List;

public interface WorldDAI extends BaseQuery {

    @Select("SELECT id, name, width, height FROM worlds WHERE name = ?{1}")
    WorldDO getByName(String name) throws SQLException;

    @Select("SELECT name FROM worlds ORDER BY id DESC")
    List<String> getAllNames() throws SQLException;

    @Update("""
        INSERT INTO worlds (name, width, height) 
        VALUES (?{1.name}, ?{1.width}, ?{1.height})
        """)
    int saveWorld(WorldDO world) throws SQLException;

    @Update("DELETE FROM worlds WHERE name = ?{1}")
    void deleteByName(String name) throws SQLException;

    @Update("DELETE FROM worlds")
    void clearAll() throws SQLException;

    @Update("""
        INSERT INTO obstacles (world_id, x, y, width, height, type) 
        VALUES (?{1}, ?{2.x}, ?{2.y}, ?{2.width}, ?{2.height}, ?{2.type})
        """)
    void saveObstacle(int worldId, ObstacleDO obstacle) throws SQLException;

    // THIS IS THE ONLY CHANGE — RETURN List<> INSTEAD OF DataSet<>
    @Select("""
        SELECT x, y, width, height, type 
        FROM obstacles 
        WHERE world_id = ?{1}
        """)
    List<ObstacleDO> getObstacles(int worldId) throws SQLException;
}