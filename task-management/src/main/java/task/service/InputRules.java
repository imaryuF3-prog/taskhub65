package task.service;

import java.util.Map;

public final class InputRules {
    private InputRules() {}

    public static boolean blank(String value) {
        return value == null || value.codePoints().allMatch(c -> Character.isWhitespace(c) || Character.isSpaceChar(c));
    }

    public static void length(Map<String, String> errors, String field, String value, int max, boolean required) {
        if (required && blank(value)) {
            errors.put(field, "E001");
        } else if (value != null && value.codePointCount(0, value.length()) > max) {
            errors.put(field, "E002");
        }
    }
}
