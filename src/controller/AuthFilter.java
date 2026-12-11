package controller;

import model.bean.User;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;

/** Filter phân quyền phía server cho /watchlist (User/Admin) và /admin/* (chỉ Admin). */
public class AuthFilter implements Filter {
    @Override public void init(FilterConfig config) { }
    @Override public void destroy() { }

    @Override
    public void doFilter(ServletRequest rawRequest, ServletResponse rawResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) rawRequest;
        HttpServletResponse response = (HttpServletResponse) rawResponse;

        User user = getCurrentUser(request);
        String ctx = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.startsWith(ctx) ? uri.substring(ctx.length()) : uri;

        if (user == null) {
            String next;
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String query = request.getQueryString();
                next = (query == null || query.isEmpty()) ? path : path + "?" + query;
            } else {
                next = path.startsWith("/admin") ? "/admin/movies" : "/watchlist";
            }
            response.setStatus(HttpServletResponse.SC_SEE_OTHER);
            response.setHeader("Location", ctx + "/login?next=" + URLEncoder.encode(next, "UTF-8"));
            return;
        }

        if ((path.startsWith("/admin/") || "/admin".equals(path)) && !user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) { return null; }
        synchronized (session) {
            Object value = session.getAttribute(BaseServlet.SESSION_USER);
            return value instanceof User ? (User) value : null;
        }
    }
}
