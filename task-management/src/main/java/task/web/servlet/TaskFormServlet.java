package task.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import task.common.BusinessDates;
import task.model.TaskForm;
import task.service.TaskService;
import task.web.Web;

abstract class TaskFormServlet extends HttpServlet {
    protected final TaskService tasks = new TaskService();

    protected TaskForm readForm(HttpServletRequest request, Integer taskId) {
        return new TaskForm(taskId, request.getParameter("taskName"), request.getParameter("categoryId"),
                request.getParameter("limitDate"), request.getParameter("userId"),
                request.getParameter("statusCode"), request.getParameter("memo"));
    }

    protected void show(HttpServletRequest request, HttpServletResponse response, TaskForm form, String mode)
            throws ServletException, IOException {
        var options = tasks.loadMasterOptions();
        request.setAttribute("taskForm", form);
        request.setAttribute("formMode", mode);
        request.setAttribute("categories", options.categories());
        request.setAttribute("users", options.users());
        request.setAttribute("statuses", options.statuses());
        request.setAttribute("today", BusinessDates.today(Clock.systemUTC()));
        Web.formToken(request);
        Web.render(request, response, "task-form");
    }
}
