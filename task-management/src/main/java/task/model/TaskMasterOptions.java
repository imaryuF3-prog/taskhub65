package task.model;

import java.util.List;

public record TaskMasterOptions(List<Category> categories, List<LoginUser> users, List<Status> statuses) {
}
