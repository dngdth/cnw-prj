package controller;

import model.bean.User;
import model.bo.MovieBO;
import model.bo.WatchlistBO;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

abstract class BaseServlet extends HttpServlet {
    static final String SESSION_USER = "currentUser";
    static final String SESSION_CSRF = "csrf";

    protected final MovieBO movieBO = new MovieBO();
    protected final WatchlistBO watchlistBO = new WatchlistBO();

    protected User currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) { return null; }
        synchronized (session) {
            Object value = session.getAttribute(SESSION_USER);
            return value instanceof User ? (User) value : null;
        }
    }

    protected boolean validCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) { return false; }
        Object expected;
        synchronized (session) { expected = session.getAttribute(SESSION_CSRF); }
        return expected != null && expected.equals(request.getParameter("csrf"));
    }

    protected String safeNextPath(String rawNext) {
        if (rawNext == null || rawNext.isEmpty()) { return null; }
        if (!rawNext.startsWith("/") || rawNext.startsWith("//")) { return null; }
        if (rawNext.indexOf('\r') >= 0 || rawNext.indexOf('\n') >= 0 || rawNext.indexOf('\\') >= 0) { return null; }
        if (rawNext.startsWith("/login") || rawNext.startsWith("/register") || rawNext.startsWith("/logout")) { return null; }
        return rawNext;
    }

    protected void redirect(HttpServletResponse response, String location) {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", location);
    }

    protected Set<Integer> savedIds(HttpServletRequest request) {
        User user = currentUser(request);
        return user == null ? Collections.emptySet() : watchlistBO.savedIds(user.getId());
    }

    protected void view(HttpServletRequest request, HttpServletResponse response, String name, String title, String active)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute(SESSION_CSRF) == null) { session.setAttribute(SESSION_CSRF, UUID.randomUUID().toString()); }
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
