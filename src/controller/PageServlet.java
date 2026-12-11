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
        String message = "Trang đang tạm gián đoạn. Vui lòng thử lại sau.";
        if (code == 403) { message = "Bạn không có quyền truy cập trang này."; }
        else if (code == 404) { message = "Trang bạn tìm không tồn tại."; }
        error(request, response, code, message);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
