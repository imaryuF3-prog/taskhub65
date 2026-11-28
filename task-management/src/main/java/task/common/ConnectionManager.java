package task.common;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public final class ConnectionManager {
    public Connection getConnection() throws SQLException {
        try {
            DataSource pool = InitialContext.doLookup("java:comp/env/jdbc/TaskDB");
            return pool.getConnection();
        } catch (NamingException error) {
            throw new SQLException("TaskDB data source is unavailable", error);
        }
    }
}
