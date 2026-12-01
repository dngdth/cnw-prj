package controller;

import model.bean.Movie;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/movies", "/movie"})
public class MovieServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/movie".equals(request.getServletPath())) {
            Movie movie = movieBO.detail(request.getParameter("id"));
            if (movie == null) { error(request, response, 404, "Bộ phim bạn tìm chưa có trong thư viện."); return; }
            request.setAttribute("movie", movie);
            request.setAttribute("related", movieBO.related(movie));
            view(request, response, "detail", movie.getTitle(), "movies");
            return;
        }
        request.setAttribute("catalog", movieBO.browse(request.getParameter("q"), request.getParameter("genre"),
            request.getParameter("year"), request.getParameter("sort"), request.getParameter("page")));
        view(request, response, "catalog", "Khám phá phim", "movies");
    }
}
