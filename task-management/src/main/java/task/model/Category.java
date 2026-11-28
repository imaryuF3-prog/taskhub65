package task.model;

import java.time.*;

public record Category(int categoryId, String categoryName, Instant updateDatetime) {
}
