package model.bean;

/** Các tham số đã được BO chuẩn hóa trước khi gửi cho DAO. */
public class MovieQuery {
    private String keyword = "";
    private String genre = "";
    private String sort = "popular";
    private int year;
    private int page = 1;
    private int pageSize = 8;
    private int offset;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public int getOffset() { return offset; }
    public void setOffset(int offset) { this.offset = offset; }
}
