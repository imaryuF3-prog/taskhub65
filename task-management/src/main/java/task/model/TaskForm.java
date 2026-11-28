package task.model;

public record TaskForm(Integer taskId, String taskName, String categoryId, String limitDate,
                       String userId, String statusCode, String memo) {
    public static TaskForm initial(String userId) {
        return new TaskForm(null, "", "", "", userId, "00", "");
    }

    public static TaskForm from(Task task) {
        return new TaskForm(task.taskId(), task.taskName(), Integer.toString(task.categoryId()),
                task.limitDate() == null ? "" : task.limitDate().toString(), task.userId(),
                task.statusCode(), task.memo() == null ? "" : task.memo());
    }
}
