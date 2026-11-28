package task.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import task.model.Category;
import task.model.LoginUser;
import task.model.Status;

public final class TaskMasterDao {
    public List<Category> listCategories(Connection conn) throws SQLException {
        var result = new ArrayList<Category>();
        String sql = "SELECT category_id, category_name, update_datetime FROM m_category ORDER BY category_id";
        try (var statement = conn.prepareStatement(sql); var rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new Category(rows.getInt("category_id"), rows.getString("category_name"),
                        rows.getTimestamp("update_datetime").toInstant()));
            }
        }
        return result;
    }

    public List<LoginUser> listUsers(Connection conn) throws SQLException {
        var result = new ArrayList<LoginUser>();
        try (var statement = conn.prepareStatement("SELECT user_id, user_name FROM m_user ORDER BY user_id");
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new LoginUser(rows.getString("user_id"), rows.getString("user_name")));
            }
        }
        return result;
    }

    public List<Status> listStatuses(Connection conn) throws SQLException {
        var result = new ArrayList<Status>();
        String sql = "SELECT status_code, status_name, update_datetime FROM m_status ORDER BY status_code";
        try (var statement = conn.prepareStatement(sql); var rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new Status(rows.getString("status_code"), rows.getString("status_name"),
                        rows.getTimestamp("update_datetime").toInstant()));
            }
        }
        return result;
    }
}
