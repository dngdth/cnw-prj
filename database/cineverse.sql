-- Dữ liệu minh họa cho bài thực hành Java Servlet/JSP MVC.
-- Không xóa hay thay đổi các database có sẵn của bạn.
CREATE DATABASE IF NOT EXISTS cineverse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cineverse;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS genres (
    id INT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    slug VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movies (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(180) NOT NULL,
    original_title VARCHAR(180) NOT NULL,
    release_year SMALLINT NOT NULL,
    duration SMALLINT NOT NULL,
    country VARCHAR(100) NOT NULL,
    director VARCHAR(160) NOT NULL,
    cast_names VARCHAR(400) NOT NULL,
    synopsis TEXT NOT NULL,
    tagline VARCHAR(200) NOT NULL,
    poster VARCHAR(100) NOT NULL,
    backdrop VARCHAR(100) NOT NULL DEFAULT '',
    trailer_id VARCHAR(11) NOT NULL DEFAULT '',
    rating DECIMAL(3,1) NOT NULL,
    age_rating VARCHAR(20) NOT NULL,
    genre_id INT NOT NULL,
    popularity INT NOT NULL DEFAULT 0,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_movie_genre FOREIGN KEY (genre_id) REFERENCES genres(id),
    INDEX idx_movies_genre_year (genre_id, release_year),
    INDEX idx_movies_popularity (popularity)
) ENGINE=InnoDB;

-- Nâng cấp database đã tạo từ bản chỉ xem phim, giữ nguyên dữ liệu/ID hiện có.
ALTER TABLE movies MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT,
    MODIFY COLUMN rating DECIMAL(3,1) NOT NULL;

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

-- Tài khoản mẫu (PBKDF2WithHmacSHA256, 600000 vòng lặp):
--   admin  / Admin@123  (ADMIN)
--   viewer / Viewer@123 (USER)
INSERT IGNORE INTO users (id, username, full_name, password_hash, role) VALUES
(1, 'admin', 'Quản trị viên', 'pbkdf2$600000$A8VigKZX0wyCEmrzeoEE8Q==$rleQFiPSYb3Yac5IjB4pyNNXItF4FEw/ItMhREFwkdM=', 'ADMIN'),
(2, 'viewer', 'Người xem mẫu', 'pbkdf2$600000$BqEkTNVzTRRGgxK5gSb1KQ==$1yOo5KMz8dM1vtsbEeOBAT5WUKUlNc7zEKOyK+il9Iw=', 'USER');

-- INSERT IGNORE giúp chạy lại mà không ghi đè dữ liệu đã chỉnh sửa.
INSERT IGNORE INTO genres (id, name, slug) VALUES
(1,'Khoa học viễn tưởng','sci-fi'),(2,'Chính kịch','drama'),
(3,'Hành động','action'),(4,'Hoạt hình','animation'),(5,'Lãng mạn','romance'),(6,'Giật gân','thriller');

-- Điểm và nhãn độ tuổi bên dưới là dữ liệu mẫu, không phải đánh giá/phân loại chính thức.
INSERT IGNORE INTO movies
(id,title,original_title,release_year,duration,country,director,cast_names,synopsis,tagline,poster,backdrop,trailer_id,rating,age_rating,genre_id,popularity,featured) VALUES
(1,'Dune: Hành tinh cát — Phần hai','Dune: Part Two',2024,166,'Mỹ','Denis Villeneuve','Timothée Chalamet, Zendaya, Rebecca Ferguson',
'Paul Atreides đồng hành cùng Chani và người Fremen trên hành tinh Arrakis, tìm con đường chống lại những thế lực đã hủy hoại gia đình mình. Giữa tình yêu, trách nhiệm và những viễn cảnh về tương lai, Paul phải lựa chọn số phận của bản thân và cả một vũ trụ.',
'Định mệnh được viết trên cát.','dune-2.jpg','dune-backdrop.jpg','Way9Dexny3w',8.5,'16+',1,120,TRUE),
(2,'Hố đen tử thần','Interstellar',2014,169,'Mỹ','Christopher Nolan','Matthew McConaughey, Anne Hathaway, Jessica Chastain',
'Khi Trái Đất dần không còn phù hợp với sự sống, cựu phi công Cooper tham gia chuyến thám hiểm xuyên qua hố sâu vũ trụ để tìm một mái nhà mới cho nhân loại. Ở khoảng cách không thể đong đếm, tình cha con trở thành sợi dây nối liền không gian và thời gian.',
'Tình yêu vượt qua mọi chiều không gian.','interstellar.jpg','','zSWdZVtXT7E',8.7,'13+',1,115,FALSE),
(3,'Oppenheimer','Oppenheimer',2023,180,'Mỹ','Christopher Nolan','Cillian Murphy, Emily Blunt, Robert Downey Jr.',
'Chân dung nhà vật lý J. Robert Oppenheimer trong hành trình dẫn dắt Dự án Manhattan. Bộ phim đan xen những phát kiến khoa học, các mối quan hệ và cuộc đấu tranh với hậu quả của một phát minh làm thay đổi thế giới.',
'Một phát minh thay đổi cả thế giới.','oppenheimer.jpg','','uYPbbksJxIg',8.3,'16+',2,110,FALSE),
(4,'Kẻ đánh cắp giấc mơ','Inception',2010,148,'Mỹ','Christopher Nolan','Leonardo DiCaprio, Joseph Gordon-Levitt, Elliot Page',
'Dom Cobb có khả năng xâm nhập vào giấc mơ để đánh cắp bí mật. Một nhiệm vụ đặc biệt yêu cầu anh làm điều ngược lại: gieo một ý tưởng vào tiềm thức. Càng tiến sâu vào những tầng mơ, ranh giới giữa thực và ảo càng trở nên mong manh.',
'Ý tưởng có thể thay đổi mọi thứ.','inception.jpg','','YoHD9XEInc0',8.8,'13+',1,108,FALSE),
(5,'Vùng đất linh hồn','Spirited Away',2001,125,'Nhật Bản','Hayao Miyazaki','Rumi Hiiragi, Miyu Irino, Mari Natsuki',
'Cô bé Chihiro bước vào một thế giới kỳ lạ nơi các linh hồn nghỉ ngơi. Để cứu cha mẹ và trở về nhà, em phải học cách tự lập, tìm những người bạn mới và ghi nhớ mình là ai giữa vô vàn phép thuật.',
'Một chuyến đi để tìm lại chính mình.','spirited-away.jpg','','ByXuk9QqQkk',8.6,'P',4,106,FALSE),
(6,'Người Dơi','The Batman',2022,176,'Mỹ','Matt Reeves','Robert Pattinson, Zoë Kravitz, Paul Dano',
'Trong những năm đầu bảo vệ Gotham, Bruce Wayne lần theo các mật mã của một kẻ sát nhân bí ẩn. Cuộc điều tra đưa anh tới những góc tối của thành phố và đặt ra câu hỏi về ý nghĩa thật sự của công lý.',
'Ánh sáng bắt đầu từ bóng tối.','the-batman.jpg','','mqqft2x_Aa4',7.8,'16+',3,104,FALSE),
(7,'Những kẻ khờ mộng mơ','La La Land',2016,128,'Mỹ','Damien Chazelle','Ryan Gosling, Emma Stone, John Legend',
'Mia khao khát trở thành diễn viên, còn Sebastian muốn mở một câu lạc bộ jazz. Hai người gặp nhau ở Los Angeles, cùng nuôi dưỡng đam mê và tình yêu, trước khi những cơ hội mới đưa họ đến các ngã rẽ khác nhau.',
'Dành cho những người luôn mơ ước.','la-la-land.jpg','','0pdqf4P9MB8',8.0,'13+',5,102,FALSE),
(8,'Ký sinh trùng','Parasite',2019,132,'Hàn Quốc','Bong Joon-ho','Song Kang-ho, Lee Sun-kyun, Cho Yeo-jeong',
'Gia đình Kim sống trong căn hộ bán hầm và chật vật kiếm sống. Khi con trai có cơ hội làm gia sư cho một gia đình giàu có, một chuỗi sắp đặt bắt đầu, dần làm lộ những khoảng cách xã hội và bí mật khó lường.',
'Hai gia đình. Hai thế giới. Một ngôi nhà.','parasite.jpg','','5xH0HfJHsaY',8.5,'18+',6,100,FALSE),
(9,'Muôn kiếp nhân duyên','Past Lives',2023,106,'Mỹ, Hàn Quốc','Celine Song','Greta Lee, Teo Yoo, John Magaro',
'Nora và Hae Sung là hai người bạn thuở nhỏ bị chia xa khi gia đình Nora rời Hàn Quốc. Nhiều năm sau, họ gặp lại tại New York và cùng nhìn lại những lựa chọn đã định hình cuộc đời mình.',
'Nếu chúng ta gặp nhau ở một cuộc đời khác.','past-lives.jpg','','kA244xewjcI',7.9,'13+',5,98,FALSE),
(10,'Cuộc chiến đa vũ trụ','Everything Everywhere All at Once',2022,139,'Mỹ','Daniel Kwan, Daniel Scheinert','Michelle Yeoh, Stephanie Hsu, Ke Huy Quan',
'Evelyn, một người chủ tiệm giặt là, bất ngờ khám phá khả năng kết nối với các phiên bản của mình ở những vũ trụ song song. Giữa hỗn loạn, điều quan trọng nhất lại nằm trong những mối quan hệ rất đỗi đời thường.',
'Mọi cuộc đời đều dẫn về gia đình.','everything-everywhere.jpg','','wxN1T1uxQ2g',7.8,'16+',3,96,FALSE),
(11,'Tội phạm nhân bản 2049','Blade Runner 2049',2017,164,'Mỹ','Denis Villeneuve','Ryan Gosling, Harrison Ford, Ana de Armas',
'Trong tương lai, sĩ quan K phát hiện một bí mật có thể làm đảo lộn trật tự xã hội. Hành trình tìm lời giải đưa anh đến gặp Rick Deckard và đối diện câu hỏi về ký ức, bản sắc và ý nghĩa của việc làm người.',
'Ký ức nào khiến ta trở thành con người?','blade-runner.jpg','','gCcx85zbxz4',8.0,'16+',1,94,FALSE),
(12,'Khách sạn đế vương','The Grand Budapest Hotel',2014,99,'Mỹ, Đức','Wes Anderson','Ralph Fiennes, Tony Revolori, Saoirse Ronan',
'Gustave H., người quản lý tận tụy của một khách sạn nổi tiếng, cùng cậu nhân viên Zero vướng vào câu chuyện về một bức tranh quý và cuộc tranh chấp gia sản. Một chuyến phiêu lưu đầy màu sắc về tình bạn và một thế giới đang biến mất.',
'Một câu chuyện khác thường ở một nơi khác thường.','grand-budapest.jpg','','1Fg5iWmQjwk',8.1,'16+',2,92,FALSE);
