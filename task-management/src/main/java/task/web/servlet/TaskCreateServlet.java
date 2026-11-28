package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import task.web.Web;
import task.model.TaskForm;
import task.service.ValidationException;

@WebServlet("/tasks/new")
public final class TaskCreateServlet extends TaskFormServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        show(request, response, TaskForm.initial(Web.actor(request).userId()), "create");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TaskForm form = readForm(request, null);
        try {
            tasks.create(form);
        } catch (ValidationException invalid) {
            Web.errors(request, invalid, true);
            show(request, response, form, "create");
            return;
        }
        Web.flash(request, "I001", "/tasks");
        Web.redirect(request, response, "/tasks");
    }
}
