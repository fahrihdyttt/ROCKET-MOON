-- Opsional: game sudah membuat database & tabel ini otomatis saat pertama dijalankan.
CREATE DATABASE IF NOT EXISTS rocket_game CHARACTER SET utf8mb4;
USE rocket_game;

CREATE TABLE IF NOT EXISTS players (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(15) NOT NULL UNIQUE,
    high_score INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
