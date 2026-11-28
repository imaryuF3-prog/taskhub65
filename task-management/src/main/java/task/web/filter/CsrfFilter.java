package task.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import task.common.CsrfTokens;
import task.web.Web;

public final class CsrfFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        var reply = (HttpServletResponse) response;
        if ("POST".equals(http.getMethod())
                && !CsrfTokens.matches(http.getSession(false), http.getParameter("csrfToken"))) {
            reply.setHeader("Cache-Control", "no-store");
            reply.setStatus(403);
            Web.message(http, "E022");
            Web.render(http, reply, "error");
            return;
        }
        chain.doFilter(request, response);
    }
}
