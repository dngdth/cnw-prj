package model.bean;

import java.util.List;

public class Catalog {
    private List<Movie> movies;
    private List<Genre> genres;
    private List<Integer> years;
    private MovieQuery query;
    private int total;
    private int totalPages;

    public List<Movie> getMovies() { return movies; }
    public void setMovies(List<Movie> movies) { this.movies = movies; }
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public List<Integer> getYears() { return years; }
    public void setYears(List<Integer> years) { this.years = years; }
    public MovieQuery getQuery() { return query; }
    public void setQuery(MovieQuery query) { this.query = query; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
