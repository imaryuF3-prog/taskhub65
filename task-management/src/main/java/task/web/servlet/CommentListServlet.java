package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;


@WebServlet("/tasks/comments")
public final class CommentListServlet extends CommentServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int taskId = Web.id(request, "id");
        Web.takeFlash(request, target(taskId));
        show(request, response, taskId);
    }
}
