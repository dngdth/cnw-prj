# Cineverse — Java Web MVC

Website giới thiệu và quản lý phim bằng Java Servlet, JSP/JSTL và JDBC MariaDB. Giữ cấu trúc `src/` và `WebContent/`, không dùng Maven hoặc Spring.

## Chức năng

- Trang chủ, thư viện và chi tiết phim, trailer YouTube.
- Tìm theo tên phim hoặc đạo diễn; lọc thể loại/năm; sắp xếp và phân trang.
- Lưu/bỏ lưu phim theo phiên truy cập, tối đa 50 phim, hết hạn sau 60 phút không hoạt động.
- Quản lý thêm, sửa, xóa phim trực tiếp trong database.
- Form có kiểm tra dữ liệu và CSRF token; xóa phim có bước xác nhận.

Dữ liệu khởi tạo gồm 12 phim và 6 thể loại. Điểm và nhãn độ tuổi là dữ liệu minh họa.

## Yêu cầu

- JDK 8 trở lên, thiết lập `JAVA_HOME` tới thư mục JDK.
- Tomcat 8.5 hoặc 9 (`javax.servlet`). Tomcat 10+ không chạy trực tiếp mã nguồn này.
- MySQL/MariaDB, có thể dùng XAMPP.
- PowerShell trên Windows để chạy các script có sẵn.

## Cài đặt và chạy

1. Clone repo và mở thư mục dự án:

```powershell
git clone https://github.com/dngdth/cnw-prj.git
cd cnw-prj
```

2. Bật Tomcat và MySQL trong XAMPP.
3. Import `database/cineverse.sql` bằng phpMyAdmin với charset UTF-8. Hoặc chạy script, thay đường dẫn theo máy:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\setup-database.ps1 -MySqlHome 'C:\xampp\mysql'
```

Nếu tài khoản MySQL có mật khẩu, thêm `-User root -AskPassword`.

4. Cấu hình kết nối trong `src/model/dao/database.properties`:

```properties
db.url=jdbc:mariadb://localhost:3306/cineverse?connectTimeout=5000&socketTimeout=10000
db.user=root
db.password=
```

Các giá trị mặc định dành cho XAMPP local. Không đưa mật khẩu thật lên GitHub. Có thể dùng các biến môi trường `CINE_URL`, `CINE_USER`, `CINE_PASSWORD` của tiến trình Tomcat; khởi động lại Tomcat sau khi thay biến môi trường.

5. Build và triển khai vào Tomcat:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\deploy.ps1 -TomcatHome 'C:\xampp\tomcat'
```

Script biên dịch Java tương thích Java 8, chép resource, tạo WAR và copy vào Tomcat. Đường dẫn mặc định trong script dành cho máy phát triển ban đầu; hãy truyền `-TomcatHome` nếu khác.

6. Mở **http://localhost:8080/cnw-prj/** sau khi Tomcat nhận WAR.

Tên ứng dụng lấy từ tên thư mục. Nếu giữ tên thư mục cũ `prj_CNW_2`, URL là `http://localhost:8080/prj_CNW_2/`. Apache cổng 80 không thực thi Servlet/JSP.

Sau khi sửa mã nguồn, chạy lại script để cập nhật. Để chỉ đóng gói WAR, thêm `-BuildOnly`. Trong VS Code có thể dùng **Ctrl + Shift + B** sau khi sửa đường dẫn Tomcat trong `deploy.ps1` và `.vscode/settings.json`.

## Cấu trúc MVC

```text
src/
├── controller/             Servlet: nhận HTTP, gọi BO, forward/redirect
└── model/
    ├── bean/              Movie, Genre, Catalog, MovieQuery, MovieForm
    ├── bo/                Nghiệp vụ và kiểm tra dữ liệu
    └── dao/               Kết nối JDBC và truy vấn SQL
WebContent/
├── assets/                CSS, JavaScript, SVG và ảnh phim
└── WEB-INF/
    ├── views/             JSP và các fragment dùng chung
    ├── lib/               MariaDB Connector/J và JSTL
    └── web.xml
 database/cineverse.sql      Schema và dữ liệu mẫu
 scripts/setup-database.ps1  Import database
 deploy.ps1                 Biên dịch, đóng gói và triển khai
```

Luồng xử lý: `Browser → Servlet → BO → DAO → Database`, sau đó dữ liệu được trả qua Bean và Servlet chuyển tới JSP.

Chỉ DAO làm việc với JDBC/SQL. Controller gọi BO, BO gọi DAO. JSP dùng EL/JSTL để hiển thị, không gọi BO/DAO và không có scriptlet. Các JSP nằm trong `WEB-INF/views`, không truy cập trực tiếp bằng URL.

## Quản lý phim

Mở `/admin/movies` hoặc chọn **Quản lý phim** trên menu:

- **Thêm phim mới**: nhập thông tin rồi nhấn **Lưu phim mới**.
- **Sửa**: cập nhật form rồi nhấn **Lưu cập nhật**.
- **Xóa**: kiểm tra phim và nhấn **Xác nhận xóa phim**.

Thay đổi được ghi vào MariaDB và hiển thị ngay khi tải lại thư viện. Database tự sinh ID cho phim mới. Script SQL dùng `INSERT IGNORE` khi nhập dữ liệu mẫu, không ghi đè bản ghi có cùng ID; chạy lại có thể bổ sung lại các phim mẫu đã xóa.

Poster/ảnh nền dùng tên file trong `WebContent/assets/images`. Để trống poster sẽ dùng ảnh mặc định. Muốn thêm ảnh mới, đặt file vào thư mục này và triển khai lại.

Bản học tập chưa có đăng nhập; các route quản lý chỉ chấp nhận truy cập từ localhost. Danh sách phim đã lưu nằm trong HTTP session, chưa lưu lâu dài theo tài khoản.

## Các route chính

| Route | Chức năng |
| --- | --- |
| `/` hoặc `/home` | Trang chủ |
| `/movies` | Tìm kiếm, lọc và thư viện |
| `/movie?id=1` | Chi tiết phim |
| `/watchlist` | Phim đã lưu theo phiên |
| `/admin/movies` | Danh sách quản lý |
| `/admin/movies/new` | Thêm phim |
| `/admin/movies/edit?id=1` | Sửa phim |
| `/admin/movies/delete?id=1` | Xác nhận xóa |
| `/about` | Giới thiệu website |

## Hình ảnh

Poster từ [The Movie Database](https://www.themoviedb.org/); ảnh nền Dune: Part Two từ [IMAX](https://www.imax.com/movie/dune-part-two). Quyền đối với hình ảnh và trailer thuộc các chủ sở hữu tương ứng. Website phục vụ học tập, không cung cấp phim đầy đủ.
