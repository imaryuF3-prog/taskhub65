package task.model;

import java.time.*;

public record Task(int taskId, String taskName, int categoryId, LocalDate limitDate, String userId,
                   String statusCode, String memo, Instant createDatetime, Instant updateDatetime) {
}
