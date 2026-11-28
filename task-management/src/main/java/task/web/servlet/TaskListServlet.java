package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import task.service.TaskService;

@WebServlet("/tasks")
public final class TaskListServlet extends HttpServlet {
    private final TaskService tasks = new TaskService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var rows = tasks.list();
        request.setAttribute("tasks", rows);
        Web.takeFlash(request, "/tasks");
        if (rows.isEmpty()) {
            request.setAttribute("emptyMessage", Web.text("I010"));
        }
        Web.render(request, response, "tasks");
    }
}
