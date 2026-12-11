# Cineverse — Java Web MVC

Website giới thiệu và quản lý phim bằng Java Servlet, JSP/JSTL và JDBC MariaDB. Giữ nguyên cấu trúc `src/` và `WebContent/`, mô hình MVC kết hợp Bean – BO – DAO, tương thích Java 8 và Tomcat 8.5/9 (`javax.servlet`), không dùng Maven hoặc Spring.

## Chức năng & Phân quyền

| Chức năng | Guest | User | Admin |
| --- | :---: | :---: | :---: |
| Xem trang chủ, thư viện, chi tiết phim, trailer | Có | Có | Có |
| Tìm kiếm (tên phim, tên gốc, đạo diễn), lọc thể loại/năm, sắp xếp, phân trang | Có | Có | Có |
| Đăng ký tài khoản mới (`/register`), đăng nhập (`/login`) | Có | — | — |
| Đăng xuất (`POST /logout` có CSRF) | — | Có | Có |
| Lưu / bỏ lưu phim theo tài khoản (`/watchlist`, tối đa 50 phim) | Chuyển tới `/login` | Có | Có |
| Quản lý thêm, sửa, xóa phim (`/admin/movies*`) | Chuyển tới `/login` | Chặn (`403`) | Có |

- Phân quyền được kiểm soát ở phía server bằng `AuthFilter` (kết hợp kiểm tra vai trò trong `AdminMovieServlet` và `WatchlistServlet`), không chỉ ẩn nút trên giao diện.
- Mật khẩu được băm bằng `PBKDF2WithHmacSHA256` (salt ngẫu nhiên 16 byte, 600.000 vòng lặp, so sánh constant-time).
- Toàn bộ truy vấn dùng JDBC `PreparedStatement`; form `POST` có kiểm tra CSRF token; đăng nhập thành công tạo mới session để chống Session Fixation; chuyển hướng sau đăng nhập chỉ chấp nhận đường dẫn nội bộ hợp lệ.

Dữ liệu khởi tạo gồm 12 phim và 6 thể loại. Điểm và nhãn độ tuổi là dữ liệu minh họa.

## Yêu cầu môi trường

- JDK 8 trở lên, thiết lập `JAVA_HOME` tới thư mục JDK.
- Apache Tomcat 8.5 hoặc 9 (`javax.servlet`). Tomcat 10+ (`jakarta.servlet`) không chạy trực tiếp mã nguồn này.
- MariaDB / MySQL (có thể dùng XAMPP).
- PowerShell trên Windows để chạy các script cài đặt và build.

## Cơ sở dữ liệu (4 bảng)

- `genres`: danh mục thể loại phim (`id`, `name`, `slug`).
- `movies`: thông tin phim, khóa ngoại `genre_id → genres(id)`.
- `users`: tài khoản người dùng (`id`, `username`, `full_name`, `password_hash`, `role ENUM('USER','ADMIN')`, `created_at`).
- `user_watchlist`: phim đã lưu theo tài khoản (`user_id`, `movie_id`, `created_at`), khóa chính `(user_id, movie_id)`, khóa ngoại `ON DELETE CASCADE` tới `users(id)` và `movies(id)`.

## Cài đặt, nâng cấp database và chạy website

1. Clone repo và mở thư mục dự án:

```powershell
git clone https://github.com/dngdth/cnw-prj.git
cd cnw-prj
```

2. Bật MySQL/MariaDB (ví dụ trong XAMPP).

3. **Cài mới database** (tạo đủ 4 bảng + 12 phim mẫu + 2 tài khoản demo):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\setup-database.ps1 -MySqlHome 'C:\xampp\mysql'
```

Hoặc **nâng cấp database đã có sẵn dữ liệu phim** (chỉ thêm bảng `users`, `user_watchlist`, không đụng tới bảng `movies`/`genres`):

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' --default-character-set=utf8mb4 -u root -e "source database/migrate_auth.sql"
```

Nếu tài khoản MySQL có mật khẩu, thêm `-User root -AskPassword` (hoặc `-p` với lệnh `mysql.exe`).

4. Cấu hình kết nối trong `src/model/dao/database.properties` (hoặc biến môi trường `CINE_URL`, `CINE_USER`, `CINE_PASSWORD`):

```properties
db.url=jdbc:mariadb://localhost:3306/cineverse?connectTimeout=5000&socketTimeout=10000
db.user=root
db.password=
```

5. Build và triển khai WAR vào **Apache Tomcat 9** (thay đường dẫn nếu khác mặc định `C:\apache-tomcat-9`):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\deploy.ps1 -TomcatHome 'C:\apache-tomcat-9'
```

Để chỉ build file `.war` mà chưa copy sang Tomcat, thêm `-BuildOnly`.

6. Khởi động Tomcat 9 và mở **http://localhost:8080/cnw-prj/**.

## Tài khoản mẫu (chỉ dùng cho môi trường local/demo)

| Vai trò | Tên đăng nhập | Mật khẩu | Trang đích sau đăng nhập |
| --- | --- | --- | --- |
| `ADMIN` | `admin` | `Admin@123` | `/admin/movies` |
| `USER` | `viewer` | `Viewer@123` | `/` |

> **Lưu ý bảo mật:** Không triển khai website công khai lên Internet với mật khẩu mẫu trên.

## Cấu trúc mã nguồn (MVC Bean – BO – DAO)

```text
src/
├── controller/
│   ├── WebFilter.java          Encoding UTF-8, header bảo mật, CSP, bắt lỗi 503
│   ├── AuthFilter.java         Phân quyền phía server cho /watchlist và /admin/*
│   ├── BaseServlet.java        Helper session, CSRF, điều hướng an toàn, render view
│   ├── AuthServlet.java        /login, /register, /logout
│   ├── HomeServlet.java        /, /home
│   ├── MovieServlet.java       /movies, /movie
│   ├── WatchlistServlet.java   /watchlist (lưu/bỏ lưu theo tài khoản)
│   ├── AdminMovieServlet.java  /admin/movies, /new, /edit, /delete
│   └── PageServlet.java        /about, /error (403, 404, 500, 503)
└── model/
    ├── bean/                   Movie, Genre, Catalog, MovieQuery, MovieForm, User, AuthForm
    ├── bo/                     MovieBO, MovieAdminBO, AuthBO, WatchlistBO, CatalogException
    └── dao/                    DBConnection, MovieDAO, UserDAO, WatchlistDAO, DataAccessException
WebContent/
├── assets/
│   ├── css/                    style.css, admin.css, auth.css
│   ├── js/                     app.js (modal trailer YouTube)
│   └── images/                 Poster và ảnh nền phim
└── WEB-INF/
    ├── views/                  home, catalog, detail, watchlist, about, error, auth/*, admin/*, fragments/*
    ├── lib/                    mariadb-java-client, JSTL
    └── web.xml                 Thứ tự filter, session-config, error-page, cấm scriptlet
database/
├── cineverse.sql               Schema 4 bảng + dữ liệu mẫu đầy đủ
└── migrate_auth.sql            Nâng cấp an toàn thêm users & user_watchlist cho DB cũ
```

Luồng xử lý: `Browser → WebFilter → AuthFilter → Servlet → BO → DAO → MariaDB → Bean → JSP`.

## Các route chính

| Route | Quyền truy cập | Chức năng |
| --- | --- | --- |
| `/` hoặc `/home` | Tất cả | Trang chủ |
| `/movies` | Tất cả | Tìm kiếm, lọc, sắp xếp và phân trang |
| `/movie?id=1` | Tất cả | Chi tiết phim và trailer |
| `/about` | Tất cả | Giới thiệu website |
| `/register` | Guest | Đăng ký tài khoản mới (`USER`) |
| `/login` | Guest | Đăng nhập |
| `POST /logout` | User, Admin | Đăng xuất (yêu cầu CSRF token) |
| `/watchlist` | User, Admin | Danh sách phim đã lưu theo tài khoản |
| `/admin/movies` | Admin | Danh sách quản lý phim |
| `/admin/movies/new` | Admin | Thêm phim mới |
| `/admin/movies/edit?id=1` | Admin | Cập nhật thông tin phim |
| `/admin/movies/delete?id=1` | Admin | Xác nhận và xóa phim |

## Hướng dẫn kiểm thử nhanh

1. **Guest:** Mở `/`, `/movies`, `/movie?id=1`, xem trailer; bấm nút lưu phim hoặc vào `/watchlist`, `/admin/movies` → bị chuyển về `/login`.
2. **Đăng ký & Đăng nhập:** Vào `/register` tạo tài khoản mới (kiểm tra lỗi mật khẩu `< 8` ký tự, sai xác nhận, trùng username) → chuyển tới `/login` → đăng nhập sai mật khẩu báo lỗi, đăng nhập đúng chuyển về `/`.
3. **User:** Lưu/bỏ lưu phim, đăng xuất rồi đăng nhập lại kiểm tra danh sách vẫn còn; mở trực tiếp `/admin/movies` hoặc `/admin/movies/new` → nhận trang lỗi `403`.
4. **Admin:** Đăng nhập `admin` / `Admin@123` → tự chuyển tới `/admin/movies`; thêm, sửa, xóa phim (kể cả phim đang nằm trong watchlist của User khác); kiểm tra không ảnh hưởng dữ liệu phim khác.

### Chạy kiểm thử HTTP E2E tự động (JDK 11+, Tomcat 9 và MariaDB đang chạy)

```powershell
javac -encoding UTF-8 -cp "WebContent/WEB-INF/lib/*" -d tests/bin tests/CineverseHttpE2ETest.java
java -cp "tests/bin;WebContent/WEB-INF/lib/*" CineverseHttpE2ETest
```

Bộ test dùng dữ liệu tạm riêng và tự dọn dẹp sau khi chạy, giữ nguyên 12 phim gốc.

## Hình ảnh

Poster từ [The Movie Database](https://www.themoviedb.org/); ảnh nền Dune: Part Two từ [IMAX](https://www.imax.com/movie/dune-part-two). Quyền đối với hình ảnh và trailer thuộc các chủ sở hữu tương ứng. Website phục vụ học tập, không cung cấp phim đầy đủ.
