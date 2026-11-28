package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import java.util.Arrays;
import java.util.LinkedHashMap;
import task.service.AuthService;
import task.service.InputRules;
import task.service.ValidationException;
import task.common.CsrfTokens;

@WebServlet("/login")
public final class LoginServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (Web.sessionUser(request.getSession(false)) != null) {
            Web.redirect(request, response, "/menu");
            return;
        }
        Web.takeFlash(request, "/login");
        show(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String userId = request.getParameter("userId");
        String submitted = request.getParameter("password");
        var errors = new LinkedHashMap<String, String>();
        InputRules.length(errors, "userId", userId, 24, true);
        InputRules.length(errors, "password", submitted, 128, true);
        request.setAttribute("userId", userId);
        if (!errors.isEmpty()) {
            Web.errors(request, new ValidationException(errors), false);
            show(request, response);
            return;
        }
        char[] password = submitted.toCharArray();
        task.model.LoginUser user;
        try {
            user = auth.authenticate(userId, password);
        } finally {
            Arrays.fill(password, '\0');
        }
        if (user == null) {
            Web.message(request, "E010");
            show(request, response);
            return;
        }
        var previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        var session = request.getSession();
        session.setAttribute("loginUser", user);
        CsrfTokens.issue(session);
        Web.redirect(request, response, "/menu");
    }

    private void show(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Web.formToken(request);
        Web.render(request, response, "login");
    }
}
