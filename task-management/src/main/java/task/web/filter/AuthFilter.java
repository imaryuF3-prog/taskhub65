package task.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import task.web.Web;

public final class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        var reply = (HttpServletResponse) response;
        reply.setHeader("Cache-Control", "no-store");
        var user = Web.sessionUser(http.getSession(false));
        if (user == null) {
            Web.flash(http, "E011", "/login");
            Web.redirect(http, reply, "/login");
            return;
        }
        http.setAttribute("actor", user);
        chain.doFilter(request, response);
    }
}
