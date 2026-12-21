-- Recording Studio Console App database schema
-- Tested with MySQL/MariaDB through XAMPP.
-- Run this file in phpMyAdmin or with the MySQL client before starting the app.

CREATE DATABASE IF NOT EXISTS studio_db;
USE studio_db;

CREATE TABLE IF NOT EXISTS artists (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS albums (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    `year` INT NOT NULL,
    artist_id INT NOT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (artist_id) REFERENCES artists(id)
);

CREATE TABLE IF NOT EXISTS songs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    genre VARCHAR(50) NOT NULL,
    `length` VARCHAR(10) NOT NULL,
    album_id INT NOT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (album_id) REFERENCES albums(id)
);

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(10) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_archived TINYINT(1) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS playlists (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    date_created TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id INT NOT NULL,
    is_archived TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_playlists_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS playlist_songs (
    playlist_id INT NOT NULL,
    song_id INT NOT NULL,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (playlist_id, song_id),
    CONSTRAINT fk_playlist_songs_playlist
        FOREIGN KEY (playlist_id) REFERENCES playlists(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_playlist_songs_song
        FOREIGN KEY (song_id) REFERENCES songs(id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- Small seed catalog so the application can be tested immediately.
INSERT IGNORE INTO artists (id, name, is_archived) VALUES
(1, 'Ben&Ben', 0),
(2, 'Moira Dela Torre', 0),
(3, 'Eraserheads', 0);

INSERT IGNORE INTO albums (id, name, `year`, artist_id, is_archived) VALUES
(1, 'Limasawa Street', 2019, 1, 0),
(2, 'Patawad', 2020, 2, 0),
(3, 'Ultraelectromagneticpop!', 1993, 3, 0);

INSERT IGNORE INTO songs (id, title, genre, `length`, album_id, is_archived) VALUES
(1, 'Pagtingin', 'OPM', '3:45', 1, 0),
(2, 'Araw-Araw', 'OPM', '4:08', 1, 0),
(3, 'Paubaya', 'OPM', '4:45', 2, 0),
(4, 'Pare Ko', 'OPM Rock', '5:26', 3, 0),
(5, 'Ligaya', 'OPM Rock', '4:31', 3, 0);

-- Demo accounts. Passwords are BCrypt hashes, not plain text.
-- admin / admin123
-- user / user123
INSERT IGNORE INTO users (id, username, password, email, role, is_archived) VALUES
(1, 'admin', '$2a$10$E6regDly8bzhXc1Z2Rhe3u/i0iReGQnGiTI/lJ0JPO5nNcamVqqu6', 'admin@example.com', 'ADMIN', 0),
(2, 'user', '$2a$10$urxnBL/9.fwdANkxmYjlWO8fUIybwa0vswMhzF4NmPCqMUeN2nrs2', 'user@example.com', 'USER', 0);

INSERT IGNORE INTO playlists (id, name, user_id, is_archived) VALUES
(1, 'OPM Favorites', 2, 0);

INSERT IGNORE INTO playlist_songs (playlist_id, song_id) VALUES
(1, 1),
(1, 3),
(1, 5);
