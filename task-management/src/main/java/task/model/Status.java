package task.model;

import java.time.*;

public record Status(String statusCode, String statusName, Instant updateDatetime) {
}
