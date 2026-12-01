package controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/watchlist")
public class WatchlistServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("movies", movieBO.saved(savedIds(request)));
        view(request, response, "watchlist", "Phim đã lưu", "watchlist");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("csrf") == null
                || !session.getAttribute("csrf").equals(request.getParameter("csrf"))) {
            error(request, response, 403, "Phiên làm việc đã thay đổi. Hãy tải lại trang và thử lại."); return;
        }
        try {
            synchronized (session) {
                session.setAttribute("savedIds", movieBO.updateSaved(savedIds(request), request.getParameter("id"), request.getParameter("action")));
            }
            // Post/Redirect/Get: chỉ chuyển tới route cố định trong ứng dụng.
            response.setStatus(HttpServletResponse.SC_SEE_OTHER);
            response.setHeader("Location", request.getContextPath() + "/watchlist");
        } catch (IllegalArgumentException e) { error(request, response, 400, e.getMessage()); }
    }
}
