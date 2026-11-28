package task.service;

import java.security.GeneralSecurityException;
import task.common.PasswordHasher;
import task.dao.UserDao;
import task.model.LoginUser;

public final class AuthService {
    private static final String DUMMY_HASH = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
    private final Database db = new Database();
    private final UserDao users = new UserDao();
    private final PasswordHasher hasher = new PasswordHasher();

    public LoginUser authenticate(String userId, char[] password) {
        var user = db.read(conn -> users.findById(conn, userId));
        try {
            boolean matches = hasher.matches(password, user == null ? DUMMY_HASH : user.password());
            return user != null && matches ? new LoginUser(user.userId(), user.userName()) : null;
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("Password verification failed", error);
        }
    }
}
