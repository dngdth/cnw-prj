package controller;

import model.bo.MovieBO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

abstract class BaseServlet extends HttpServlet {
    protected final MovieBO movieBO = new MovieBO();

    @SuppressWarnings("unchecked")
    protected Set<Integer> savedIds(HttpServletRequest request) {
        HttpSession session = request.getSession();
        synchronized (session) {
            Object saved = session.getAttribute("savedIds");
            return saved == null ? Collections.emptySet() : new LinkedHashSet<>((Set<Integer>) saved);
        }
    }

    protected void view(HttpServletRequest request, HttpServletResponse response, String name, String title, String active)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute("csrf") == null) { session.setAttribute("csrf", UUID.randomUUID().toString()); }
        }
        request.setAttribute("savedIds", savedIds(request));
        request.setAttribute("pageTitle", title);
        request.setAttribute("activePage", active);
        request.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(request, response);
    }

    protected void error(HttpServletRequest request, HttpServletResponse response, int code, String message)
            throws ServletException, IOException {
        response.setStatus(code);
        request.setAttribute("errorCode", code);
        request.setAttribute("errorMessage", message);
        view(request, response, "error", "Có chút gián đoạn", "");
    }
}
