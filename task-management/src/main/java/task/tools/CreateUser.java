package task.tools;

import java.io.Console;
import java.sql.DriverManager;
import java.util.Arrays;
import java.util.LinkedHashMap;
import task.common.PasswordHasher;
import task.service.InputRules;

public final class CreateUser {
    private CreateUser() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            throw new IllegalArgumentException("Usage: CreateUser <jdbc-url> <database-user> <user-id> <display-name>");
        }
        Console console = System.console();
        String dbPassword = System.getenv("TASK_DB_PASSWORD");
        String supplied = System.getenv("TASK_NEW_USER_PASSWORD");
        if (dbPassword == null && console == null || supplied == null && console == null) {
            throw new IllegalArgumentException("Use an interactive console or provide both password environment variables");
        }
        if (dbPassword == null) {
            char[] entered = console.readPassword("Database password: ");
            if (entered == null) {
                throw new IllegalArgumentException("Database password input was cancelled");
            }
            dbPassword = new String(entered);
            Arrays.fill(entered, '\0');
        }
        char[] password = supplied == null ? console.readPassword("New account password: ") : supplied.toCharArray();
        if (password == null) {
            throw new IllegalArgumentException("Password input was cancelled");
        }
        String hash;
        try {
            var errors = new LinkedHashMap<String, String>();
            InputRules.length(errors, "userId", args[2], 24, true);
            InputRules.length(errors, "userName", args[3], 20, true);
            InputRules.length(errors, "password", new String(password), 128, true);
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException("Invalid values for " + errors.keySet());
            }
            hash = new PasswordHasher().hash(password);
        } finally {
            Arrays.fill(password, '\0');
        }
        String sql = "INSERT INTO m_user (user_id, password, user_name) VALUES (?, ?, ?)";
        try (var connection = DriverManager.getConnection(args[0], args[1], dbPassword);
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, args[2]);
            statement.setString(2, hash);
            statement.setString(3, args[3]);
            statement.executeUpdate();
        }
        System.out.println("Account created.");
    }
}
