package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import task.service.TaskService;

@WebServlet("/tasks/delete")
public final class TaskDeleteServlet extends HttpServlet {
    private final TaskService tasks = new TaskService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var task = tasks.findEditable(Web.id(request, "id"), Web.actor(request).userId());
        request.setAttribute("task", task);
        Web.message(request, "C001");
        Web.formToken(request);
        Web.render(request, response, "task-delete");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        tasks.delete(Web.id(request, "taskId"), Web.actor(request).userId());
        Web.flash(request, "I003", "/tasks");
        Web.redirect(request, response, "/tasks");
    }
}
