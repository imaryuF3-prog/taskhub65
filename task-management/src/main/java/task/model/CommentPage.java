package task.model;

import java.util.List;

public record CommentPage(TaskListRow task, List<CommentRow> comments) {
}
