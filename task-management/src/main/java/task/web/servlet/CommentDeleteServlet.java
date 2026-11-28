package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;


@WebServlet("/tasks/comments/delete")
public final class CommentDeleteServlet extends CommentServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int taskId = Web.id(request, "taskId");
        comments.delete(taskId, Web.id(request, "commentId"), Web.actor(request).userId());
        Web.flash(request, "I006", target(taskId));
        Web.redirect(request, response, target(taskId));
    }
}
