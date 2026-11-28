package task.service;

import java.sql.Connection;
import java.sql.SQLException;
import task.common.ConnectionManager;

final class Database {
    private final ConnectionManager manager = new ConnectionManager();

    @FunctionalInterface
    interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    <T> T read(Work<T> work) {
        try (Connection conn = manager.getConnection()) {
            return work.run(conn);
        } catch (SQLException error) {
            throw new DataAccessException(error);
        }
    }

    <T> T transaction(Work<T> work) {
        return read(conn -> {
            conn.setAutoCommit(false);
            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException error) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackFailure) {
                    error.addSuppressed(rollbackFailure);
                }
                throw error;
            }
        });
    }
}
