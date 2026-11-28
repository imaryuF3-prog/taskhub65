package task.model;

import java.time.*;
import java.time.format.DateTimeFormatter;

public record CommentRow(Comment comment, String authorName) {
    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withZone(ZoneId.of("Asia/Tokyo"));
    public String postedAt() {
        return DISPLAY_TIME.format(comment.updateDatetime());
    }
}
