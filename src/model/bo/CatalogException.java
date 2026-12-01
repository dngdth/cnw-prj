package model.bo;

public class CatalogException extends RuntimeException {
    public CatalogException(Throwable cause) { super("Không thể tải thư viện phim lúc này.", cause); }
}
