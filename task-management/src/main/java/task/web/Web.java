package task.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import task.common.CsrfTokens;
import task.common.MessageCatalog;
import task.common.RequestIds;
import task.model.FlashMessage;
import task.model.LoginUser;
import task.service.ValidationException;

public final class Web {
    private static final Map<String, String> LABELS = Map.of(
            "userId", "ユーザID", "password", "パスワード", "taskName", "タスク名",
            "categoryId", "カテゴリ", "statusCode", "ステータス", "memo", "メモ",
            "limitDate", "期限", "comment", "コメント");
    private static final Map<String, String> LIMITS = Map.of(
            "userId", "24", "password", "128", "taskName", "50", "memo", "100", "comment", "100");

    private Web() {}

    public static LoginUser actor(HttpServletRequest request) {
        return (LoginUser) request.getAttribute("actor");
    }

    public static LoginUser sessionUser(HttpSession session) {
        return session == null ? null : (LoginUser) session.getAttribute("loginUser");
    }

    public static int id(HttpServletRequest request, String field) {
        try {
            return RequestIds.parsePositiveInt(request.getParameter(field));
        } catch (IllegalArgumentException invalid) {
            throw new BadRequestException();
        }
    }

    public static void render(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher("/WEB-INF/jsp/" + page + ".jsp").forward(request, response);
    }

    public static void formToken(HttpServletRequest request) {
        request.setAttribute("csrfToken", CsrfTokens.issue(request.getSession()));
    }

    public static void redirect(HttpServletRequest request, HttpServletResponse response, String target) {
        response.setStatus("POST".equals(request.getMethod()) ? 303 : 302);
        response.setHeader("Location", request.getContextPath() + target);
    }

    public static void flash(HttpServletRequest request, String id, String target) {
        request.getSession().setAttribute("flash", new FlashMessage(id, target));
    }

    public static void takeFlash(HttpServletRequest request, String target) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        synchronized (session) {
            if (session.getAttribute("flash") instanceof FlashMessage flash && flash.target().equals(target)) {
                session.removeAttribute("flash");
                message(request, flash.id());
            }
        }
    }

    public static void message(HttpServletRequest request, String id) {
        request.setAttribute("messageId", id);
        request.setAttribute("message", MessageCatalog.format(id, Map.of()));
    }

    public static String text(String id) {
        return MessageCatalog.format(id, Map.of());
    }

    public static void errors(HttpServletRequest request, ValidationException invalid, boolean taskForm) {
        var messages = new LinkedHashMap<String, String>();
        invalid.errors().forEach((field, id) -> {
            String label = taskForm && field.equals("userId") ? "担当者" : LABELS.get(field);
            messages.put(field, MessageCatalog.format(id,
                    Map.of("項目名", label, "上限", LIMITS.getOrDefault(field, ""))));
        });
        request.setAttribute("fieldErrors", invalid.errors());
        request.setAttribute("fieldMessages", messages);
    }

    public static final class BadRequestException extends RuntimeException {}
}
