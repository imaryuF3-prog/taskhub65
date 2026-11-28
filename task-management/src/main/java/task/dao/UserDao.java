package task.dao;

import java.sql.Connection;
import java.sql.SQLException;
import task.model.User;

public final class UserDao {
    public User findById(Connection conn, String userId) throws SQLException {
        String sql = "SELECT user_id, password, user_name, update_datetime FROM m_user WHERE user_id = ?";
        try (var statement = conn.prepareStatement(sql)) {
            statement.setString(1, userId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? new User(rows.getString("user_id"), rows.getString("password"),
                        rows.getString("user_name"), rows.getTimestamp("update_datetime").toInstant()) : null;
            }
        }
    }
}
