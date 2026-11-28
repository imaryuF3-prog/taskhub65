package task.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import task.service.ForbiddenException;
import task.service.NotFoundException;
import task.web.Web;

public final class ErrorFilter implements Filter {
    private static final Logger LOG = Logger.getLogger(ErrorFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var http = (HttpServletRequest) request;
        var reply = (HttpServletResponse) response;
        reply.setHeader("X-Content-Type-Options", "nosniff");
        try {
            chain.doFilter(request, response);
        } catch (Web.BadRequestException invalid) {
            error(http, reply, 400, "E022");
        } catch (NotFoundException missing) {
            error(http, reply, 404, "E020");
        } catch (ForbiddenException forbidden) {
            error(http, reply, 403, "E021");
        } catch (RuntimeException | ServletException unexpected) {
            String correlationId = UUID.randomUUID().toString();
            String route = http.getHttpServletMapping().getPattern();
            LOG.log(Level.WARNING, () -> "Request " + correlationId + " route=" + route
                    + " exception=" + unexpected.getClass().getName());
            if (reply.isCommitted()) {
                throw new ServletException("Response committed, request " + correlationId);
            }
            error(http, reply, 500, "E900");
        }
    }

    private static void error(HttpServletRequest request, HttpServletResponse response, int status, String id)
            throws IOException, ServletException {
        if (!response.isCommitted()) {
            response.resetBuffer();
            response.setHeader("Cache-Control", "no-store");
            response.setStatus(status);
            Web.message(request, id);
            Web.render(request, response, "error");
        }
    }
}
