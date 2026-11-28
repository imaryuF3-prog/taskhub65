package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import task.model.TaskForm;
import task.service.ValidationException;

@WebServlet("/tasks/edit")
public final class TaskEditServlet extends TaskFormServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var row = tasks.findEditable(Web.id(request, "id"), Web.actor(request).userId());
        show(request, response, TaskForm.from(row.task()), "edit");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int taskId = Web.id(request, "taskId");
        TaskForm form = readForm(request, taskId);
        try {
            tasks.update(taskId, Web.actor(request).userId(), form);
        } catch (ValidationException invalid) {
            Web.errors(request, invalid, true);
            show(request, response, form, "edit");
            return;
        }
        Web.flash(request, "I002", "/tasks");
        Web.redirect(request, response, "/tasks");
    }
}
