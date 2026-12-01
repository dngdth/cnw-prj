package controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("featured", movieBO.featured());
        request.setAttribute("catalog", movieBO.browse(null, null, null, "popular", "1"));
        view(request, response, "home", "Khám phá thế giới điện ảnh", "home");
    }
}
