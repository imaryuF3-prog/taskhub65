package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.service.CommentService;
import task.web.Web;

abstract class CommentServlet extends HttpServlet {
    protected final CommentService comments = new CommentService();

    protected String target(int taskId) {
        return "/tasks/comments?id=" + taskId;
    }

    protected void show(HttpServletRequest request, HttpServletResponse response, int taskId)
            throws ServletException, IOException {
        var page = comments.load(taskId);
        request.setAttribute("task", page.task());
        request.setAttribute("comments", page.comments());
        request.setAttribute("confirmMessage", Web.text("C002"));
        if (page.comments().isEmpty()) {
            request.setAttribute("emptyMessage", Web.text("I011"));
        }
        Web.formToken(request);
        Web.render(request, response, "comments");
    }
}
