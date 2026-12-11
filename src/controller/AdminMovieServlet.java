package controller;

import model.bean.Movie;
import model.bean.MovieForm;
import model.bean.User;
import model.bo.MovieAdminBO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(urlPatterns = {"/admin/movies", "/admin/movies/new", "/admin/movies/edit", "/admin/movies/delete"})
public class AdminMovieServlet extends BaseServlet {
    private final MovieAdminBO adminBO = new MovieAdminBO();

    private boolean requireAdmin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user != null && user.isAdmin()) { return true; }
        error(request, response, 403, "Bạn không có quyền truy cập trang quản trị.");
        return false;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireAdmin(request, response)) { return; }
        String path = request.getServletPath();
        try {
            if (path.endsWith("/new")) { form(request, response, adminBO.newForm()); return; }
            if (path.endsWith("/edit")) {
                MovieForm form = adminBO.editForm(request.getParameter("id"));
                if (form == null) { error(request, response, 404, "Phim cần sửa không tồn tại."); return; }
                form(request, response, form); return;
            }
            if (path.endsWith("/delete")) {
                Movie movie = movieBO.detail(request.getParameter("id"));
                if (movie == null) { error(request, response, 404, "Phim cần xóa không tồn tại."); return; }
                request.setAttribute("movie", movie);
                view(request, response, "admin/delete", "Xác nhận xóa phim", "admin"); return;
            }
            request.setAttribute("catalog", movieBO.browse(request.getParameter("q"), request.getParameter("genre"),
                request.getParameter("year"), request.getParameter("sort"), request.getParameter("page")));
            HttpSession session = request.getSession();
            synchronized (session) {
                request.setAttribute("notice", session.getAttribute("adminNotice"));
                session.removeAttribute("adminNotice");
            }
            view(request, response, "admin/list", "Quản lý phim", "admin");
        } catch (IllegalArgumentException e) { error(request, response, 400, e.getMessage()); }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!requireAdmin(request, response)) { return; }
        if (!validCsrf(request)) {
            error(request, response, 403, "Phiên làm việc đã thay đổi. Hãy tải lại trang trước khi lưu."); return;
        }
        HttpSession session = request.getSession(false);
        String path = request.getServletPath();
        try {
            if (path.endsWith("/delete")) {
                adminBO.delete(request.getParameter("id"));
                synchronized (session) { session.setAttribute("adminNotice", "Đã xóa phim khỏi cơ sở dữ liệu."); }
            } else if (path.endsWith("/new") || path.endsWith("/edit")) {
                Map<String, String> values = new LinkedHashMap<>();
                for (String field : MovieAdminBO.FIELDS) { values.put(field, request.getParameter(field)); }
                String rawId = request.getParameter("id");
                MovieForm result = adminBO.save(path.endsWith("/edit") ? (rawId == null ? "" : rawId) : null, values);
                if (!result.isValid()) { response.setStatus(400); form(request, response, result); return; }
                synchronized (session) {
                    session.setAttribute("adminNotice", "Đã " + (path.endsWith("/new") ? "thêm" : "cập nhật")
                        + " phim #" + result.getId() + " vào cơ sở dữ liệu.");
                }
            } else { error(request, response, 405, "Chọn thêm, sửa hoặc xóa phim từ trang quản lý."); return; }
            redirect(response, request.getContextPath() + "/admin/movies");
        } catch (IllegalArgumentException e) { error(request, response, 400, e.getMessage()); }
    }

    private void form(HttpServletRequest request, HttpServletResponse response, MovieForm form) throws ServletException, IOException {
        request.setAttribute("form", form);
        request.setAttribute("genres", adminBO.genres());
        Set<String> resources = getServletContext().getResourcePaths("/assets/images/");
        List<String> images = new ArrayList<>();
        if (resources != null) {
            for (String path : resources) { if (!path.endsWith("/")) { images.add(path.substring(path.lastIndexOf('/') + 1)); } }
        }
        Collections.sort(images); request.setAttribute("imageNames", images);
        view(request, response, "admin/form", form.getId() == 0 ? "Thêm phim mới" : "Cập nhật phim", "admin");
    }
}
