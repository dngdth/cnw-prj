package model.bean;

/** JavaBean: chỉ chứa dữ liệu, không truy vấn database. */
public class Genre {
    private int id;
    private String name;
    private String slug;
    private int movieCount;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public int getMovieCount() { return movieCount; }
    public void setMovieCount(int movieCount) { this.movieCount = movieCount; }
}
