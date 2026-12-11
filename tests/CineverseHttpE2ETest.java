import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Kiểm thử HTTP end-to-end trên Tomcat 9 và MariaDB đang chạy.
 * Tự tạo dữ liệu tạm và dọn dẹp sau khi chạy, giữ nguyên 12 phim gốc.
 */
public class CineverseHttpE2ETest {
    private static final String BASE = env("CINE_BASE_URL", "http://localhost:8080/cnw-prj");
    private static final String DB_URL = env("CINE_URL", "jdbc:mariadb://localhost:3306/cineverse");
    private static final String DB_USER = env("CINE_USER", "root");
    private static final String DB_PASSWORD = env("CINE_PASSWORD", "");
    private static final Pattern CSRF_PATTERN = Pattern.compile("name=\"csrf\"\\s+value=\"([^\"]+)\"");

    public static void main(String[] args) throws Exception {
        String testUser = "e2e_test_user";
        List<Integer> tempMovieIds = new ArrayList<>();
        cleanup(testUser, tempMovieIds);

        try {
            // 1. Guest: xem, tìm kiếm, lọc, phân trang, chi tiết, trailer, 404, bị chặn watchlist & admin
            BrowserSession guest = new BrowserSession();
            HttpResponse<String> home = guest.get("/");
            assertEq(200, home.statusCode(), "Guest GET /");
            assertContains(home.body(), "Đăng nhập", "Guest header must show Đăng nhập");
            assertContains(home.body(), "Đăng ký", "Guest header must show Đăng ký");
            assertNotContains(home.body(), "/admin/movies", "Guest must not see Quản lý phim");
            assertContains(home.body(), "/login?next=%2Fmovie%3Fid%3D1", "Guest card save must link to /login?next=/movie?id=1");

            assertContains(guest.get("/movies?q=Dune&genre=sci-fi&year=2024&sort=rating&page=1").body(),
                "Dune: Part Two", "Search + filter + sort");
            assertContains(guest.get("/movies?page=2").body(), "Trang 2 / 2", "Pagination page 2");

            HttpResponse<String> detail = guest.get("/movie?id=1");
            assertEq(200, detail.statusCode(), "Guest detail");
            assertContains(detail.body(), "Way9Dexny3w", "Detail trailer ID");
            assertContains(detail.body(), "Đăng nhập để lưu phim", "Guest detail save prompt");

            assertEq(404, guest.get("/movie?id=99999").statusCode(), "Missing movie -> 404");
            assertEq(404, guest.get("/khong-ton-tai").statusCode(), "Missing route -> 404");
            assertEq(303, guest.get("/watchlist").statusCode(), "Guest GET /watchlist -> 303");
            assertEq(303, guest.get("/admin/movies").statusCode(), "Guest GET /admin/movies -> 303");
            assertEq(303, guest.post("/admin/movies/delete", map("id", "1")).statusCode(), "Guest POST /admin/movies/delete -> 303");
            assertNotContains(guest.get("/login?next=//evil.com").body(), "evil.com", "Open redirect blocked");

            // 2. Đăng ký, trùng username, đăng nhập sai/đúng, quay lại trang phim (next), đổi JSESSIONID
            BrowserSession user1 = new BrowserSession();
            String regCsrf = extractCsrf(user1.get("/register").body());

            HttpResponse<String> badReg = user1.post("/register", map(
                "csrf", regCsrf, "fullName", "Người Dùng E2E", "username", testUser,
                "password", "short77", "confirmPassword", "short77"));
            assertEq(400, badReg.statusCode(), "Short password -> 400");
            assertNotContains(badReg.body(), "short77", "Password must not be echoed in form");

            HttpResponse<String> okReg = user1.post("/register", map(
                "csrf", regCsrf, "fullName", "Người Dùng E2E", "username", testUser,
                "password", "E2ePass@123", "confirmPassword", "E2ePass@123"));
            assertEq(303, okReg.statusCode(), "Valid register -> 303");
            assertEq("/cnw-prj/login", location(okReg), "Register redirects to /login");

            String regCsrf2 = extractCsrf(user1.get("/register").body());
            HttpResponse<String> dupReg = user1.post("/register", map(
                "csrf", regCsrf2, "fullName", "Người Dùng E2E", "username", testUser,
                "password", "E2ePass@123", "confirmPassword", "E2ePass@123"));
            assertEq(400, dupReg.statusCode(), "Duplicate username -> 400");

            HttpResponse<String> loginWithNext = user1.get("/login?next=%2Fmovie%3Fid%3D1");
            String loginCsrf = extractCsrf(loginWithNext.body());
            String sidBefore = user1.jsessionId();

            assertEq(401, user1.post("/login", map(
                "csrf", loginCsrf, "username", testUser, "password", "WrongPass@123")).statusCode(), "Wrong password -> 401");

            HttpResponse<String> okLogin = user1.post("/login", map(
                "csrf", loginCsrf, "username", testUser, "password", "E2ePass@123", "next", "/movie?id=1"));
            assertEq(303, okLogin.statusCode(), "Valid login -> 303");
            assertEq("/cnw-prj/movie?id=1", location(okLogin), "Login with next returns to movie detail");
            assertTrue(!sidBefore.equals(user1.jsessionId()), "JSESSIONID must rotate on login");

            HttpResponse<String> userHome = user1.get("/");
            assertContains(userHome.body(), "Người Dùng E2E", "User name shown in header");
            assertContains(userHome.body(), "Phim đã lưu", "User sees Phim đã lưu");
            assertNotContains(userHome.body(), "/admin/movies", "User must not see Quản lý phim");
            assertNotContains(userHome.body(), "pbkdf2$", "Password hash must never appear in HTML");
            String u1Csrf = extractCsrf(userHome.body());

            // 3. Phân quyền User bị chặn 403 khi truy cập trực tiếp /admin/*
            assertEq(403, user1.get("/admin/movies").statusCode(), "User GET /admin/movies -> 403");
            assertEq(403, user1.get("/admin/movies/new").statusCode(), "User GET /admin/movies/new -> 403");
            assertEq(403, user1.post("/admin/movies/new", map("csrf", u1Csrf, "title", "Hack")).statusCode(), "User POST /admin/movies/new -> 403");
            assertEq(403, user1.post("/admin/movies/edit", map("csrf", u1Csrf, "id", "1")).statusCode(), "User POST /admin/movies/edit -> 403");
            assertEq(403, user1.post("/admin/movies/delete", map("csrf", u1Csrf, "id", "1")).statusCode(), "User POST /admin/movies/delete -> 403");

            // 4. Watchlist: lưu, trùng, độc lập 2 tài khoản, giữ sau đăng xuất/đăng nhập lại
            assertEq(303, user1.post("/watchlist", map("csrf", u1Csrf, "id", "1", "action", "add")).statusCode(), "Add #1");
            assertEq(303, user1.post("/watchlist", map("csrf", u1Csrf, "id", "2", "action", "add")).statusCode(), "Add #2");
            assertEq(303, user1.post("/watchlist", map("csrf", u1Csrf, "id", "1", "action", "add")).statusCode(), "Duplicate add #1");
            assertContains(user1.get("/watchlist").body(), "2 bộ phim trong danh sách", "User1 has 2 unique movies");

            BrowserSession viewer = new BrowserSession();
            String vCsrf0 = extractCsrf(viewer.get("/login").body());
            assertEq(303, viewer.post("/login", map("csrf", vCsrf0, "username", "viewer", "password", "Viewer@123")).statusCode(), "Viewer login");
            String vCsrf = extractCsrf(viewer.get("/").body());
            assertEq(303, viewer.post("/watchlist", map("csrf", vCsrf, "id", "3", "action", "add")).statusCode(), "Viewer add #3");
            assertContains(viewer.get("/watchlist").body(), "1 bộ phim trong danh sách", "Viewer watchlist independent");

            assertEq(303, user1.post("/logout", map("csrf", u1Csrf)).statusCode(), "User1 logout");
            assertEq(303, user1.get("/watchlist").statusCode(), "Logged out user1 -> 303");

            String reCsrf = extractCsrf(user1.get("/login").body());
            HttpResponse<String> reLogin = user1.post("/login", map("csrf", reCsrf, "username", testUser, "password", "E2ePass@123"));
            assertEq(303, reLogin.statusCode(), "User1 re-login");
            assertEq("/cnw-prj/", location(reLogin), "User default landing is /");
            HttpResponse<String> u1WlAfter = user1.get("/watchlist");
            assertContains(u1WlAfter.body(), "2 bộ phim trong danh sách", "Watchlist persists across sessions");
            String u1Csrf2 = extractCsrf(u1WlAfter.body());

            // 5. Kiểm thử đồng thời (race condition): đã có 49 phim, gửi đồng thời 5 request lưu 5 phim khác nhau -> chỉ đúng 50
            insertTempMovies(tempMovieIds, 52);
            int user1Id = findUserId(testUser);
            try (Connection c = openDb();
                 PreparedStatement ps = c.prepareStatement("INSERT IGNORE INTO user_watchlist (user_id, movie_id) VALUES (?, ?)")) {
                for (int i = 0; i < 47; i++) { // 2 phim sẵn (#1, #2) + 47 = 49 phim
                    ps.setInt(1, user1Id);
                    ps.setInt(2, tempMovieIds.get(i));
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            assertEq(49, countWatchlist(user1Id), "Precondition: user1 has 49 movies");

            int concurrentRequests = 5;
            ExecutorService pool = Executors.newFixedThreadPool(concurrentRequests);
            CountDownLatch ready = new CountDownLatch(concurrentRequests);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < concurrentRequests; i++) {
                final String movieIdStr = String.valueOf(tempMovieIds.get(47 + i));
                Callable<Integer> task = () -> {
                    ready.countDown();
                    start.await();
                    return user1.post("/watchlist", map("csrf", u1Csrf2, "id", movieIdStr, "action", "add")).statusCode();
                };
                futures.add(pool.submit(task));
            }
            ready.await();
            start.countDown();
            int okCount = 0;
            int rejectedCount = 0;
            for (Future<Integer> f : futures) {
                int code = f.get();
                if (code == 303) { okCount++; }
                else if (code == 400) { rejectedCount++; }
                else { throw new AssertionError("Unexpected status under concurrency: " + code); }
            }
            pool.shutdown();
            assertEq(1, okCount, "Exactly 1 concurrent save should succeed at 49->50");
            assertEq(4, rejectedCount, "Remaining 4 concurrent saves must be rejected with 400");
            assertEq(50, countWatchlist(user1Id), "Final watchlist count must not exceed 50");

            assertEq(303, user1.post("/watchlist", map("csrf", u1Csrf2, "id", "1", "action", "remove")).statusCode(), "Remove movie #1");

            // 6. Admin: đăng nhập -> /admin/movies, CRUD đầy đủ, xóa phim đang nằm trong watchlist của user khác
            BrowserSession admin = new BrowserSession();
            String aCsrf0 = extractCsrf(admin.get("/login").body());
            HttpResponse<String> aLogin = admin.post("/login", map("csrf", aCsrf0, "username", "admin", "password", "Admin@123"));
            assertEq(303, aLogin.statusCode(), "Admin login -> 303");
            assertEq("/cnw-prj/admin/movies", location(aLogin), "Admin landing is /admin/movies");
            String aCsrf = extractCsrf(admin.get("/admin/movies/new").body());

            assertEq(400, admin.post("/admin/movies/new", map("csrf", aCsrf, "title", "", "synopsis", "")).statusCode(), "Invalid admin form -> 400");

            Map<String, String> movieData = new LinkedHashMap<>();
            movieData.put("csrf", aCsrf);
            movieData.put("title", "Phim E2E Final");
            movieData.put("originalTitle", "Final E2E Movie");
            movieData.put("releaseYear", "2025");
            movieData.put("duration", "115");
            movieData.put("country", "Việt Nam");
            movieData.put("director", "E2E Director");
            movieData.put("castNames", "Cast A, Cast B");
            movieData.put("synopsis", "Phim kiểm thử E2E lần cuối.");
            movieData.put("tagline", "Final test");
            movieData.put("poster", "placeholder.svg");
            movieData.put("backdrop", "");
            movieData.put("trailerId", "");
            movieData.put("rating", "8.1");
            movieData.put("ageRating", "13+");
            movieData.put("genreId", "1");
            movieData.put("popularity", "20");
            movieData.put("featured", "");
            assertEq(303, admin.post("/admin/movies/new", movieData).statusCode(), "Admin create movie");

            int createdId = findMovieIdByTitle("Phim E2E Final");
            assertTrue(createdId > 0, "Created movie exists");
            tempMovieIds.add(createdId);

            movieData.put("id", String.valueOf(createdId));
            movieData.put("title", "Phim E2E Final (Updated)");
            assertEq(303, admin.post("/admin/movies/edit", movieData).statusCode(), "Admin edit movie");
            assertContains(admin.get("/movie?id=" + createdId).body(), "Phim E2E Final (Updated)", "Edited title rendered");

            assertEq(303, viewer.post("/watchlist", map("csrf", vCsrf, "id", String.valueOf(createdId), "action", "add")).statusCode(), "Viewer bookmarks new movie");
            assertEq(303, admin.post("/admin/movies/delete", map("csrf", aCsrf, "id", String.valueOf(createdId))).statusCode(), "Admin deletes bookmarked movie");
            tempMovieIds.remove(Integer.valueOf(createdId));
            assertEq(404, admin.get("/movie?id=" + createdId).statusCode(), "Deleted movie -> 404");

            System.out.println("ALL_CINEVERSE_E2E_TESTS_PASSED");
        } finally {
            cleanup(testUser, tempMovieIds);
            int remaining = countMovies();
            if (remaining != 12) {
                throw new AssertionError("Expected 12 original movies after cleanup, found " + remaining);
            }
            System.out.println("CLEANUP_OK_12_ORIGINAL_MOVIES_INTACT");
        }
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isEmpty()) ? fallback : value;
    }

    private static Connection openDb() throws Exception {
        Class.forName("org.mariadb.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void insertTempMovies(List<Integer> ids, int count) throws Exception {
        String sql = "INSERT INTO movies (title, original_title, release_year, duration, country, director, "
            + "cast_names, synopsis, tagline, poster, backdrop, trailer_id, rating, age_rating, genre_id, popularity, featured) "
            + "VALUES (?, ?, 2025, 100, 'VN', 'Test', 'Test', 'Test', '', 'placeholder.svg', '', '', 7.0, 'P', 1, 0, FALSE)";
        try (Connection c = openDb(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 1; i <= count; i++) {
                ps.setString(1, "Temp E2E Movie " + i);
                ps.setString(2, "Temp E2E Movie " + i);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) { ids.add(rs.getInt(1)); }
                }
            }
        }
    }

    private static int findUserId(String username) throws Exception {
        try (Connection c = openDb(); PreparedStatement ps = c.prepareStatement("SELECT id FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private static int countWatchlist(int userId) throws Exception {
        try (Connection c = openDb(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM user_watchlist WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private static int findMovieIdByTitle(String title) throws Exception {
        try (Connection c = openDb(); PreparedStatement ps = c.prepareStatement("SELECT id FROM movies WHERE title = ?")) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    private static int countMovies() throws Exception {
        try (Connection c = openDb(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM movies");
             ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
    }

    private static void cleanup(String username, List<Integer> movieIds) throws Exception {
        try (Connection c = openDb()) {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM user_watchlist WHERE user_id IN (SELECT id FROM users WHERE username IN ('viewer', ?))")) {
                ps.setString(1, username);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE username = ?")) {
                ps.setString(1, username);
                ps.executeUpdate();
            }
            if (!movieIds.isEmpty()) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM movies WHERE id = ?")) {
                    for (Integer id : movieIds) { ps.setInt(1, id); ps.addBatch(); }
                    ps.executeBatch();
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM movies WHERE title LIKE 'Temp E2E Movie %' OR title LIKE 'Phim E2E Final%'")) {
                ps.executeUpdate();
            }
        }
    }

    private static String extractCsrf(String html) {
        Matcher m = CSRF_PATTERN.matcher(html);
        if (!m.find()) { throw new AssertionError("Missing CSRF token in HTML"); }
        return m.group(1);
    }

    private static String location(HttpResponse<?> res) {
        return res.headers().firstValue("Location").orElse("");
    }

    private static Map<String, String> map(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) { m.put(kv[i], kv[i + 1]); }
        return m;
    }

    private static void assertTrue(boolean cond, String msg) { if (!cond) { throw new AssertionError(msg); } }
    private static void assertEq(Object exp, Object act, String msg) {
        if (exp == null ? act != null : !exp.equals(act)) { throw new AssertionError(msg + " (expected=" + exp + ", actual=" + act + ")"); }
    }
    private static void assertContains(String body, String sub, String msg) {
        if (!body.contains(sub)) { throw new AssertionError(msg + " (missing: " + sub + ")"); }
    }
    private static void assertNotContains(String body, String sub, String msg) {
        if (body.contains(sub)) { throw new AssertionError(msg + " (unexpected: " + sub + ")"); }
    }

    static class BrowserSession {
        final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        final HttpClient client = HttpClient.newBuilder()
            .cookieHandler(cookies)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

        HttpResponse<String> get(String path) throws Exception {
            HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + path)).GET().build();
            return client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        }

        HttpResponse<String> post(String path, Map<String, String> form) throws Exception {
            StringBuilder body = new StringBuilder();
            for (Map.Entry<String, String> e : form.entrySet()) {
                if (body.length() > 0) { body.append('&'); }
                body.append(URLEncoder.encode(e.getKey(), "UTF-8")).append('=').append(URLEncoder.encode(e.getValue(), "UTF-8"));
            }
            HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();
            return client.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        }

        String jsessionId() {
            for (HttpCookie c : cookies.getCookieStore().getCookies()) {
                if ("JSESSIONID".equals(c.getName())) { return c.getValue(); }
            }
            return null;
        }
    }
}
