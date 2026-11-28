package task.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import task.model.Task;
import task.model.TaskListRow;

public final class TaskDao {
    private static final String COLUMNS = """
            t.task_id, t.task_name, t.category_id, t.limit_date, t.user_id, t.status_code,
            t.memo, t.create_datetime, t.update_datetime
            """;
    private static final String DISPLAY = "SELECT " + COLUMNS + """
            , c.category_name, u.user_name AS assignee_name, s.status_name
            FROM t_task t
            JOIN m_category c ON c.category_id = t.category_id
            JOIN m_user u ON u.user_id = t.user_id
            JOIN m_status s ON s.status_code = t.status_code
            """;

    public List<TaskListRow> listDisplay(Connection conn) throws SQLException {
        var result = new ArrayList<TaskListRow>();
        try (var statement = conn.prepareStatement(DISPLAY + " ORDER BY t.task_id DESC");
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(displayRow(rows));
            }
        }
        return result;
    }

    public TaskListRow findDisplayById(Connection conn, int taskId) throws SQLException {
        try (var statement = conn.prepareStatement(DISPLAY + " WHERE t.task_id = ?")) {
            statement.setInt(1, taskId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? displayRow(rows) : null;
            }
        }
    }

    public Task findByIdForUpdate(Connection conn, int taskId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM t_task t WHERE t.task_id = ? FOR UPDATE";
        try (var statement = conn.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? task(rows) : null;
            }
        }
    }

    public int insert(Connection conn, Task task) throws SQLException {
        String sql = """
                INSERT INTO t_task (task_name, category_id, limit_date, user_id, status_code, memo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (var statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, task);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Expected one inserted task");
            }
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Task ID was not generated");
                }
                return keys.getInt(1);
            }
        }
    }

    public int update(Connection conn, Task task) throws SQLException {
        String sql = """
                UPDATE t_task SET task_name = ?, category_id = ?, limit_date = ?, user_id = ?,
                status_code = ?, memo = ? WHERE task_id = ?
                """;
        try (var statement = conn.prepareStatement(sql)) {
            bind(statement, task);
            statement.setInt(7, task.taskId());
            return statement.executeUpdate();
        }
    }

    public int delete(Connection conn, int taskId) throws SQLException {
        try (var statement = conn.prepareStatement("DELETE FROM t_task WHERE task_id = ?")) {
            statement.setInt(1, taskId);
            return statement.executeUpdate();
        }
    }

    private static void bind(java.sql.PreparedStatement statement, Task task) throws SQLException {
        statement.setString(1, task.taskName());
        statement.setInt(2, task.categoryId());
        statement.setObject(3, task.limitDate(), java.sql.Types.DATE);
        statement.setString(4, task.userId());
        statement.setString(5, task.statusCode());
        statement.setString(6, task.memo());
    }

    private static TaskListRow displayRow(ResultSet row) throws SQLException {
        return new TaskListRow(task(row), row.getString("category_name"), row.getString("assignee_name"),
                row.getString("status_name"));
    }

    private static Task task(ResultSet row) throws SQLException {
        return new Task(row.getInt("task_id"), row.getString("task_name"), row.getInt("category_id"),
                row.getObject("limit_date", LocalDate.class), row.getString("user_id"), row.getString("status_code"),
                row.getString("memo"), row.getTimestamp("create_datetime").toInstant(),
                row.getTimestamp("update_datetime").toInstant());
    }
}
