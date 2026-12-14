package com.game.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan username + skor tertinggi pemain di MySQL / MariaDB.
 * Database dan tabel dibuat otomatis saat pertama kali dipakai.
 *
 * Konfigurasi (opsional) lewat environment variable:
 * ROCKET_DB_HOST, ROCKET_DB_PORT, ROCKET_DB_NAME, ROCKET_DB_USER, ROCKET_DB_PASS
 */
public class ScoreRepository {

    public static final int MAX_USERNAME_LENGTH = 15;

    // [MATERI] Pertemuan 6 - Nested Class: record di dalam class (otomatis static)
    public record ScoreEntry(String username, int score) { }

    private static final String HOST = env("ROCKET_DB_HOST", "localhost");
    private static final String PORT = env("ROCKET_DB_PORT", "3306");
    private static final String DB_NAME = env("ROCKET_DB_NAME", "rocket_game");
    private static final String USER = env("ROCKET_DB_USER", "root");
    private static final String PASS = env("ROCKET_DB_PASS", "");

    private static final String OPTIONS =
            "?sslMode=DISABLED&allowPublicKeyRetrieval=true&serverTimezone=UTC"
                    + "&connectTimeout=3000&socketTimeout=5000";

    private boolean initialized = false;

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    /** Membersihkan username: hanya huruf, angka, spasi, _ . - dan maksimal 15 karakter. */
    public static String sanitizeUsername(String raw) {
        if (raw == null) return "";
        String clean = raw.replaceAll("[^\\p{L}\\p{N} _.-]", "").trim();
        if (clean.length() > MAX_USERNAME_LENGTH) {
            clean = clean.substring(0, MAX_USERNAME_LENGTH).trim();
        }
        return clean;
    }

    private Connection connectToServer() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://" + HOST + ":" + PORT + "/" + OPTIONS, USER, PASS);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + OPTIONS, USER, PASS);
    }

    private synchronized void ensureInitialized() throws SQLException {
        if (initialized) return;

        if (!DB_NAME.matches("\\w+")) {
            throw new IllegalStateException("Nama database tidak valid: " + DB_NAME);
        }

        try (Connection c = connectToServer(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB_NAME + "` CHARACTER SET utf8mb4");
        }

        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS players ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY, "
                            + "username VARCHAR(" + MAX_USERNAME_LENGTH + ") NOT NULL UNIQUE, "
                            + "high_score INT NOT NULL DEFAULT 0, "
                            + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP "
                            + "ON UPDATE CURRENT_TIMESTAMP)");
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS game_history ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY, "
                            + "player_id INT NOT NULL, "
                            + "score INT NOT NULL, "
                            + "played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                            + "FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE)");
        }

        initialized = true;
    }

    /**
     * Menyimpan skor. Skor di database hanya naik (high score per username).
     *
     * @return skor tertinggi pemain tersebut setelah penyimpanan
     */
    public int saveScore(String username, int score) throws SQLException {
        ensureInitialized();

        try (Connection c = connect()) {
            // Rekor dan riwayat harus tersimpan dua-duanya, atau tidak sama sekali
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO players (username, high_score) VALUES (?, ?) "
                            + "ON DUPLICATE KEY UPDATE high_score = GREATEST(high_score, ?)")) {
                ps.setString(1, username);
                ps.setInt(2, score);
                ps.setInt(3, score);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO game_history (player_id, score) SELECT id, ? FROM players WHERE username = ?")) {
                ps.setInt(1, score);
                ps.setString(2, username);
                ps.executeUpdate();
            }
            c.commit();

            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT high_score FROM players WHERE username = ?")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : score;
                }
            }
        }
    }

    public List<ScoreEntry> getTopScores(int limit) throws SQLException {
        ensureInitialized();

        List<ScoreEntry> result = new ArrayList<>();
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT username, high_score FROM players "
                             + "ORDER BY high_score DESC, updated_at ASC LIMIT ?")) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new ScoreEntry(rs.getString(1), rs.getInt(2)));
                }
            }
        }
        return result;
    }
}
