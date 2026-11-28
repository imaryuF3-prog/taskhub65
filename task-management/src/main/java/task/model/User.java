package task.model;

import java.time.*;

public record User(String userId, String password, String userName, Instant updateDatetime) {
}
