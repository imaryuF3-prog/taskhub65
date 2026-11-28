package task.common;

public final class RequestIds {
    private RequestIds() {}

    public static int parsePositiveInt(String value) {
        if (value == null || !value.matches("[0-9]{1,10}")) {
            throw new IllegalArgumentException("Invalid identifier");
        }
        int id = Integer.parseInt(value);
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid identifier");
        }
        return id;
    }
}
