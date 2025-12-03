package za.co.wethinkcode.persistence.database;

import net.lemnik.eodsql.QueryTool;
import za.co.wethinkcode.persistence.database.orm.WorldDAI;
import za.co.wethinkcode.persistence.database.repository.WorldRepository;

public class RepositoryFactory {
    private static WorldDAI dai;

    private static WorldDAI getDai() {
        if (dai == null) {
            dai = QueryTool.getQuery(DatabaseManager.getInstance().getConnection(), WorldDAI.class);
        }
        return dai;
    }

    public static WorldRepository createWorldRepository() {
        return new WorldRepository(getDai());
    }
}