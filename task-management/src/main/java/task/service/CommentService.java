package task.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import task.dao.CommentDao;
import task.dao.TaskDao;
import task.model.CommentPage;

public final class CommentService {
    private final Database db = new Database();
    private final TaskDao tasks = new TaskDao();
    private final CommentDao comments = new CommentDao();

    public CommentPage load(int taskId) {
        return db.transaction(conn -> {
            var task = tasks.findDisplayById(conn, taskId);
            if (task == null) {
                throw new NotFoundException();
            }
            return new CommentPage(task, comments.listByTaskId(conn, taskId));
        });
    }

    public int post(int taskId, String actorId, String body) {
        return db.transaction(conn -> {
            lockTask(conn, taskId);
            var errors = new LinkedHashMap<String, String>();
            InputRules.length(errors, "comment", body, 100, true);
            if (!errors.isEmpty()) {
                throw new ValidationException(errors);
            }
            return comments.insert(conn, taskId, actorId, body);
        });
    }

    public void delete(int taskId, int commentId, String actorId) {
        db.transaction(conn -> {
            lockTask(conn, taskId);
            var comment = comments.findById(conn, taskId, commentId);
            if (comment == null) {
                throw new NotFoundException();
            }
            if (!actorId.equals(comment.userId())) {
                throw new ForbiddenException();
            }
            if (comments.deleteOwn(conn, taskId, commentId, actorId) != 1) {
                throw new SQLException("Expected one deleted comment");
            }
            return null;
        });
    }

    private void lockTask(Connection conn, int taskId) throws SQLException {
        if (tasks.findByIdForUpdate(conn, taskId) == null) {
            throw new NotFoundException();
        }
    }
}
