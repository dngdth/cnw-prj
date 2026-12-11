package controller;

import model.bean.AuthForm;
import model.bean.User;
import model.bo.AuthBO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {
    private static final String SESSION_AUTH_NOTICE = "authNotice";
    private final AuthBO authBO = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            error(request, response, 405, "Vui lòng dùng nút Đăng xuất trên giao diện.");
            return;
        }
        User existing = currentUser(request);
        if (existing != null) {
            redirect(response, request.getContextPath() + defaultLanding(existing));
            return;
        }
        if ("/register".equals(path)) {
            request.setAttribute("form", new AuthForm());
            view(request, response, "auth/register", "Đăng ký tài khoản", "register");
            return;
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            synchronized (session) {
                request.setAttribute("notice", session.getAttribute(SESSION_AUTH_NOTICE));
                session.removeAttribute(SESSION_AUTH_NOTICE);
            }
        }
        request.setAttribute("next", safeNextPath(request.getParameter("next")));
        request.setAttribute("form", new AuthForm());
        view(request, response, "auth/login", "Đăng nhập", "login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            handleLogout(request, response);
            return;
        }
        if (!validCsrf(request)) {
            error(request, response, 403, "Phiên làm việc đã thay đổi. Hãy tải lại trang và thử lại.");
            return;
        }
        if ("/register".equals(path)) {
            handleRegister(request, response);
            return;
        }
        handleLogin(request, response);
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String rawUsername = request.getParameter("username");
        String password = request.getParameter("password");
        String next = safeNextPath(request.getParameter("next"));

        AuthForm form = new AuthForm();
        String username = rawUsername == null ? "" : rawUsername.trim();
        form.getValues().put("username", username);

        if (username.isEmpty()) {
            form.getErrors().put("username", "Vui lòng nhập tên đăng nhập.");
        }
        if (password == null || password.isEmpty()) {
            form.getErrors().put("password", "Vui lòng nhập mật khẩu.");
        }
        if (!form.getErrors().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("next", next);
            request.setAttribute("form", form);
            view(request, response, "auth/login", "Đăng nhập", "login");
            return;
        }

        User user = authBO.authenticate(username, password);
        if (user == null) {
            form.getErrors().put("auth", "Tên đăng nhập hoặc mật khẩu không đúng.");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            request.setAttribute("next", next);
            request.setAttribute("form", form);
            view(request, response, "auth/login", "Đăng nhập", "login");
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) { oldSession.invalidate(); }
        HttpSession newSession = request.getSession(true);
        synchronized (newSession) {
            newSession.setAttribute(SESSION_USER, user);
            newSession.setAttribute(SESSION_CSRF, UUID.randomUUID().toString());
        }

        String target = defaultLanding(user);
        if (next != null && (!next.startsWith("/admin") || user.isAdmin())) {
            target = next;
        }
        redirect(response, request.getContextPath() + target);
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        AuthForm form = authBO.register(
            request.getParameter("fullName"),
            request.getParameter("username"),
            request.getParameter("password"),
            request.getParameter("confirmPassword"));
        if (!form.isValid()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("form", form);
            view(request, response, "auth/register", "Đăng ký tài khoản", "register");
            return;
        }
        HttpSession session = request.getSession(true);
        synchronized (session) {
            session.setAttribute(SESSION_AUTH_NOTICE, "Đăng ký tài khoản thành công. Vui lòng đăng nhập.");
        }
        redirect(response, request.getContextPath() + "/login");
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (currentUser(request) == null) {
            redirect(response, request.getContextPath() + "/login");
            return;
        }
        if (!validCsrf(request)) {
            error(request, response, 403, "Phiên làm việc đã thay đổi. Hãy tải lại trang và thử lại.");
            return;
        }
        HttpSession session = request.getSession(false);
        if (session != null) { session.invalidate(); }
        redirect(response, request.getContextPath() + "/");
    }

    private String defaultLanding(User user) {
        return user.isAdmin() ? "/admin/movies" : "/";
    }
}
