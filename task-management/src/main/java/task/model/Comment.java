package task.model;

import java.time.*;

public record Comment(int commentId, int taskId, String userId, String comment, Instant updateDatetime) {
}
