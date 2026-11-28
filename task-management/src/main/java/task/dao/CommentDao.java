package task.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import task.model.Comment;
import task.model.CommentRow;

public final class CommentDao {
    public List<CommentRow> listByTaskId(Connection conn, int taskId) throws SQLException {
        String sql = """
                SELECT c.comment_id, c.task_id, c.user_id, c.comment, c.update_datetime, u.user_name AS author_name
                FROM t_comment c JOIN m_user u ON u.user_id = c.user_id
                WHERE c.task_id = ? ORDER BY c.comment_id
                """;
        var result = new ArrayList<CommentRow>();
        try (var statement = conn.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new CommentRow(comment(rows), rows.getString("author_name")));
                }
            }
        }
        return result;
    }

    public int insert(Connection conn, int taskId, String authorId, String body) throws SQLException {
        String sql = "INSERT INTO t_comment (task_id, user_id, comment) VALUES (?, ?, ?)";
        try (var statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, taskId);
            statement.setString(2, authorId);
            statement.setString(3, body);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Expected one inserted comment");
            }
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Comment ID was not generated");
                }
                return keys.getInt(1);
            }
        }
    }

    public Comment findById(Connection conn, int taskId, int commentId) throws SQLException {
        String sql = """
                SELECT comment_id, task_id, user_id, comment, update_datetime FROM t_comment
                WHERE task_id = ? AND comment_id = ?
                """;
        try (var statement = conn.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, commentId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? comment(rows) : null;
            }
        }
    }

    public int deleteOwn(Connection conn, int taskId, int commentId, String authorId) throws SQLException {
        try (var statement = conn.prepareStatement(
                "DELETE FROM t_comment WHERE task_id = ? AND comment_id = ? AND user_id = ?")) {
            statement.setInt(1, taskId);
            statement.setInt(2, commentId);
            statement.setString(3, authorId);
            return statement.executeUpdate();
        }
    }

    public int deleteByTaskId(Connection conn, int taskId) throws SQLException {
        try (var statement = conn.prepareStatement("DELETE FROM t_comment WHERE task_id = ?")) {
            statement.setInt(1, taskId);
            return statement.executeUpdate();
        }
    }

    private static Comment comment(ResultSet row) throws SQLException {
        return new Comment(row.getInt("comment_id"), row.getInt("task_id"), row.getString("user_id"),
                row.getString("comment"), row.getTimestamp("update_datetime").toInstant());
    }
}
