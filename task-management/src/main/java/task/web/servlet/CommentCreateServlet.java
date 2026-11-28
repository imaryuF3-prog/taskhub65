package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import task.service.ValidationException;

@WebServlet("/tasks/comments/new")
public final class CommentCreateServlet extends CommentServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int taskId = Web.id(request, "taskId");
        String text = request.getParameter("comment");
        try {
            comments.post(taskId, Web.actor(request).userId(), text);
        } catch (ValidationException invalid) {
            request.setAttribute("comment", text);
            Web.errors(request, invalid, false);
            show(request, response, taskId);
            return;
        }
        Web.flash(request, "I005", target(taskId));
        Web.redirect(request, response, target(taskId));
    }
}
