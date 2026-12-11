package controller;

import model.bean.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/watchlist")
public class WatchlistServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(response, request.getContextPath() + "/login?next=%2Fwatchlist");
            return;
        }
        request.setAttribute("movies", watchlistBO.savedMovies(user.getId()));
        view(request, response, "watchlist", "Phim đã lưu", "watchlist");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(response, request.getContextPath() + "/login?next=%2Fwatchlist");
            return;
        }
        if (!validCsrf(request)) {
            error(request, response, 403, "Phiên làm việc đã thay đổi. Hãy tải lại trang và thử lại.");
            return;
        }
        try {
            // Luôn lấy user_id từ session đã xác thực, không lấy từ dữ liệu client gửi lên.
            watchlistBO.updateSaved(user.getId(), request.getParameter("id"), request.getParameter("action"));
            redirect(response, request.getContextPath() + "/watchlist");
        } catch (IllegalArgumentException e) { error(request, response, 400, e.getMessage()); }
    }
}
