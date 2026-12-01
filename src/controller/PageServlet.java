package controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/about", "/error"})
public class PageServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/about".equals(request.getServletPath())) {
            view(request, response, "about", "Về Cineverse", "about"); return;
        }
        Object status = request.getAttribute("javax.servlet.error.status_code");
        int code = status instanceof Integer ? (Integer) status : 404;
        error(request, response, code, code == 404 ? "Trang bạn tìm không tồn tại." : "Trang đang tạm gián đoạn. Vui lòng thử lại sau.");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
