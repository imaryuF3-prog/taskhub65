package task.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import task.common.BusinessDates;
import task.common.RequestIds;
import task.dao.CommentDao;
import task.dao.TaskDao;
import task.dao.TaskMasterDao;
import task.model.Task;
import task.model.TaskForm;
import task.model.TaskListRow;
import task.model.TaskMasterOptions;

public final class TaskService {
    private final Database db = new Database();
    private final TaskDao tasks = new TaskDao();
    private final TaskMasterDao masters = new TaskMasterDao();
    private final CommentDao comments = new CommentDao();
    private final Clock clock;

    public TaskService() {
        this(Clock.systemUTC());
    }

    public TaskService(Clock clock) {
        this.clock = clock;
    }

    public TaskMasterOptions loadMasterOptions() {
        return db.read(this::options);
    }

    public List<TaskListRow> list() {
        return db.read(tasks::listDisplay);
    }

    public TaskListRow findEditable(int taskId, String actorId) {
        return db.read(conn -> {
            TaskListRow row = tasks.findDisplayById(conn, taskId);
            requireAssignee(row == null ? null : row.task(), actorId);
            return row;
        });
    }

    public int create(TaskForm form) {
        return db.transaction(conn -> tasks.insert(conn, validated(form, null, options(conn))));
    }

    public void update(int taskId, String actorId, TaskForm form) {
        db.transaction(conn -> {
            Task previous = tasks.findByIdForUpdate(conn, taskId);
            requireAssignee(previous, actorId);
            if (tasks.update(conn, validated(form, previous, options(conn))) > 1) {
                throw new SQLException("Unexpected task update count");
            }
            return null;
        });
    }

    public void delete(int taskId, String actorId) {
        db.transaction(conn -> {
            requireAssignee(tasks.findByIdForUpdate(conn, taskId), actorId);
            comments.deleteByTaskId(conn, taskId);
            if (tasks.delete(conn, taskId) != 1) {
                throw new SQLException("Expected one deleted task");
            }
            return null;
        });
    }

    private TaskMasterOptions options(Connection conn) throws SQLException {
        return new TaskMasterOptions(masters.listCategories(conn), masters.listUsers(conn), masters.listStatuses(conn));
    }

    private static void requireAssignee(Task task, String actorId) {
        if (task == null) {
            throw new NotFoundException();
        }
        if (!task.userId().equals(actorId)) {
            throw new ForbiddenException();
        }
    }

    private Task validated(TaskForm form, Task previous, TaskMasterOptions options) {
        var errors = new LinkedHashMap<String, String>();
        InputRules.length(errors, "taskName", form.taskName(), 50, true);
        InputRules.length(errors, "memo", form.memo(), 100, false);
        Integer category = categoryId(form.categoryId());
        checkChoice(errors, "categoryId", form.categoryId(),
                options.categories().stream().anyMatch(item -> Objects.equals(item.categoryId(), category)));
        checkChoice(errors, "userId", form.userId(),
                options.users().stream().anyMatch(item -> item.userId().equals(form.userId())));
        checkChoice(errors, "statusCode", form.statusCode(),
                options.statuses().stream().anyMatch(item -> item.statusCode().equals(form.statusCode())));
        LocalDate deadline = deadline(form.limitDate(), previous, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new Task(previous == null ? 0 : previous.taskId(), form.taskName(), category, deadline,
                form.userId(), form.statusCode(), InputRules.blank(form.memo()) ? null : form.memo(), null, null);
    }

    private static Integer categoryId(String raw) {
        try {
            return RequestIds.parsePositiveInt(raw);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    private static void checkChoice(Map<String, String> errors, String field, String value, boolean exists) {
        if (InputRules.blank(value)) {
            errors.put(field, "E001");
        } else if (!exists) {
            errors.put(field, "E003");
        }
    }

    private LocalDate deadline(String raw, Task previous, Map<String, String> errors) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        LocalDate result;
        try {
            if (!raw.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                throw new DateTimeParseException("Expected ISO local date", raw, 0);
            }
            result = LocalDate.parse(raw);
            if (result.getYear() == 0) {
                throw new DateTimeParseException("Year zero is not supported", raw, 0);
            }
        } catch (DateTimeParseException invalid) {
            errors.put("limitDate", "E004");
            return null;
        }
        if (result.isBefore(BusinessDates.today(clock)) && (previous == null || !result.equals(previous.limitDate()))) {
            errors.put("limitDate", "E005");
        }
        return result;
    }
}
