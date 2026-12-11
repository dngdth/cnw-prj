-- Script nâng cấp từ bản Cineverse cũ (đã có bảng genres và movies).
-- Chỉ tạo thêm bảng users và user_watchlist, tuyệt đối không chỉnh sửa hay chèn lại bảng movies/genres.
USE cineverse;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_watchlist (
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, movie_id),
    CONSTRAINT fk_watchlist_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_watchlist_movie FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    INDEX idx_watchlist_user_created (user_id, created_at DESC)
) ENGINE=InnoDB;

-- Tài khoản mẫu cho môi trường local/test (PBKDF2WithHmacSHA256, 600000 vòng lặp):
--   admin  / Admin@123  (ADMIN)
--   viewer / Viewer@123 (USER)
INSERT IGNORE INTO users (id, username, full_name, password_hash, role) VALUES
(1, 'admin', 'Quản trị viên', 'pbkdf2$600000$A8VigKZX0wyCEmrzeoEE8Q==$rleQFiPSYb3Yac5IjB4pyNNXItF4FEw/ItMhREFwkdM=', 'ADMIN'),
(2, 'viewer', 'Người xem mẫu', 'pbkdf2$600000$BqEkTNVzTRRGgxK5gSb1KQ==$1yOo5KMz8dM1vtsbEeOBAT5WUKUlNc7zEKOyK+il9Iw=', 'USER');
