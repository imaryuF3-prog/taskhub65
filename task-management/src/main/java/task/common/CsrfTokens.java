package task.common;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class CsrfTokens {
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfTokens() {}

    public static String issue(HttpSession session) {
        synchronized (session) {
            String current = (String) session.getAttribute("csrfToken");
            if (current != null) {
                return current;
            }
            byte[] random = new byte[32];
            RANDOM.nextBytes(random);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            session.setAttribute("csrfToken", token);
            return token;
        }
    }

    public static boolean matches(HttpSession session, String submitted) {
        if (session == null || submitted == null || submitted.length() != 43) {
            return false;
        }
        Object stored = session.getAttribute("csrfToken");
        return stored instanceof String token && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), submitted.getBytes(StandardCharsets.UTF_8));
    }
}
