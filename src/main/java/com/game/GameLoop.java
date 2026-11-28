package com.game;

import com.game.db.ScoreRepository;
import com.game.db.ScoreRepository.ScoreEntry;
import com.game.fx.ExplosionManager;
import com.game.models.Asteroid;
import com.game.models.Rocket;
import com.game.sound.SoundManager;
import com.game.ui.ImageButton;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameLoop extends AnimationTimer {

    // Tingkat kesulitan: naik pelan-pelan sampai skor DIFFICULTY_MAX_SCORE, lalu tetap di level tersulit.
    private static final double DIFFICULTY_MAX_SCORE = 30000;
    private static final double BASE_SPAWN_CHANCE = 5;        // % per frame di awal game
    private static final double MAX_EXTRA_SPAWN_CHANCE = 10;  // tambahan % di kesulitan maksimum
    private static final double MAX_EXTRA_SPEED = 6;          // tambahan kecepatan asteroid di kesulitan maksimum
    private static final int LEVEL_STEP = 2000;               // hanya untuk tampilan "LEVEL"

    // Ukuran & posisi tombol / leaderboard (sesuaikan kalau desain gambarmu beda ukuran)
    private static final double BUTTON_WIDTH = 240;
    private static final double BUTTON_HEIGHT = 48;
    private static final int LEADERBOARD_SIZE = 7;               // jumlah baris = jumlah garis di leaderboard_bg.png
    private static final double LEADERBOARD_FIRST_ROW_Y = 223;   // posisi teks (baseline) baris pertama
    private static final double LEADERBOARD_ROW_HEIGHT = 63.7;   // jarak antar garis di gambar
    private static final double LEADERBOARD_RANK_X = 112;        // kolom "#"
    private static final double LEADERBOARD_NAME_X = 150;        // kolom username
    private static final double LEADERBOARD_SCORE_RIGHT_X = 482; // kolom skor (rata kanan)

    private final GraphicsContext gc;
    private final double width;
    private final double height;

    private final Rocket rocket;
    private final List<Asteroid> asteroids = new ArrayList<>();
    private final Random random = new Random();
    private final ExplosionManager explosionManager = new ExplosionManager();
    private final SoundManager soundManager = new SoundManager();

    private final Image asteroidImg;
    private final Image spaceBgImg;
    private final Image leaderboardBgImg;

    private final ImageButton startButton;
    private final ImageButton menuUsernameButton;
    private final ImageButton menuLeaderboardButton;
    private final ImageButton restartButton;
    private final ImageButton overUsernameButton;
    private final ImageButton overLeaderboardButton;
    private final ImageButton overMenuButton;
    private final ImageButton backButton;

    private final ScoreRepository repository = new ScoreRepository();
    // Semua akses database lewat satu thread supaya urutannya terjaga (simpan skor dulu, baru ambil leaderboard)
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "db-worker");
        t.setDaemon(true);
        return t;
    });
    private volatile List<ScoreEntry> leaderboard = List.of();
    private volatile String leaderboardStatus = "";
    private volatile String saveStatus = "";
    private volatile int personalBest = -1;
    private String username = "";
    private GameState previousState = GameState.MENU;

    // Variabel Custom Font Pixel
    private Font titleFont;
    private Font subtitleFont;
    private Font hudFont;

    private GameState state = GameState.MENU;
    private boolean moveLeft = false;
    private boolean moveRight = false;
    private int score = 0;

    private final Effect textShadow = new DropShadow();

    public GameLoop(GraphicsContext gc, double width, double height, Rocket rocket,
                    Image asteroidImg, Image spaceBgImg) {
        this.gc = gc;
        this.width = width;
        this.height = height;
        this.rocket = rocket;
        this.asteroidImg = asteroidImg;
        this.spaceBgImg = spaceBgImg;

        // Gambar tombol (opsional). Taruh file di src/main/resources/assets/, kalau belum ada tombol digambar otomatis.
        double btnX = (width - BUTTON_WIDTH) / 2.0;
        Image usernameBtnImg = ImageButton.loadImage("/assets/btn_username.png");
        Image leaderboardBtnImg = ImageButton.loadImage("/assets/btn_leaderboard.png");
        this.leaderboardBgImg = ImageButton.loadImage("/assets/leaderboard_bg.png");

        this.startButton = new ImageButton("MULAI (ENTER)", btnX, 470, BUTTON_WIDTH, BUTTON_HEIGHT,
                ImageButton.loadImage("/assets/btn_start.png"));
        this.menuUsernameButton = new ImageButton("USERNAME", btnX, 533, BUTTON_WIDTH, BUTTON_HEIGHT, usernameBtnImg);
        this.menuLeaderboardButton = new ImageButton("LEADERBOARD", btnX, 596, BUTTON_WIDTH, BUTTON_HEIGHT, leaderboardBtnImg);
        this.restartButton = new ImageButton("RESTART (R)", btnX, 515, BUTTON_WIDTH, BUTTON_HEIGHT,
                ImageButton.loadImage("/assets/btn_restart.png"));
        this.overUsernameButton = new ImageButton("USERNAME", btnX, 578, BUTTON_WIDTH, BUTTON_HEIGHT, usernameBtnImg);
        this.overLeaderboardButton = new ImageButton("LEADERBOARD", btnX, 641, BUTTON_WIDTH, BUTTON_HEIGHT, leaderboardBtnImg);
        this.overMenuButton = new ImageButton("MENU", btnX, 704, BUTTON_WIDTH, BUTTON_HEIGHT,
                ImageButton.loadImage("/assets/btn_menu.png"));
        this.backButton = new ImageButton("KEMBALI (ESC)", btnX, 700, BUTTON_WIDTH, BUTTON_HEIGHT,
                ImageButton.loadImage("/assets/btn_back.png"));

        loadCustomFonts();
    }

    private void loadCustomFonts() {
        try {
            // Memuat font pixel dari folder resources/font/
            titleFont = Font.loadFont(getClass().getResourceAsStream("/font/Silkscreen-Regular.ttf"), 22);
            subtitleFont = Font.loadFont(getClass().getResourceAsStream("/font/Silkscreen-Regular.ttf"), 11);
            hudFont = Font.loadFont(getClass().getResourceAsStream("/font/Silkscreen-Bold.ttf"), 14);
        } catch (Exception e) {
            System.err.println("Gagal memuat custom font, menggunakan font default.");
        }

        // Fallback jika file .ttf belum dimasukkan
        if (titleFont == null) titleFont = Font.font("Monospaced", 24);
        if (subtitleFont == null) subtitleFont = Font.font("Monospaced", 14);
        if (hudFont == null) hudFont = Font.font("Monospaced", 16);
    }

    @Override
    public void handle(long now) {
        if (state == GameState.PLAYING) {
            update();
        } else if (state == GameState.GAME_OVER) {
            explosionManager.update();
        }
        render();
    }

    private void update() {
        if (moveLeft) rocket.moveLeft();
        if (moveRight) rocket.moveRight();

        rocket.updateParticles(true);
        score += 5;

        double difficulty = Math.min(score / DIFFICULTY_MAX_SCORE, 1.0);

        if (random.nextDouble() * 100 < BASE_SPAWN_CHANCE + MAX_EXTRA_SPAWN_CHANCE * difficulty) {
            double size = 40 + random.nextInt(30);
            double xPos = random.nextInt((int) (width - size));
            double speed = 3 + random.nextInt(4) + MAX_EXTRA_SPEED * difficulty;
            asteroids.add(new Asteroid(xPos, -size, speed, size, asteroidImg));
        }

        for (int i = 0; i < asteroids.size(); i++) {
            Asteroid asteroid = asteroids.get(i);
            asteroid.update();

            if (asteroid.collidesWith(rocket)) {
                double collisionX = rocket.getX() + rocket.getWidth() / 2.0;
                double collisionY = rocket.getY() + rocket.getHeight() / 2.0;

                explosionManager.spawnExplosion(collisionX, collisionY);
                rocket.clearParticles();

                soundManager.playExplosion();
                state = GameState.GAME_OVER;
                onGameOver();
                break;
            }

            if (asteroid.getY() > height) {
                asteroids.remove(i);
                i--;
            }
        }
    }

    private void render() {
        if (spaceBgImg != null && !spaceBgImg.isError()) {
            gc.drawImage(spaceBgImg, 0, 0, width, height);
        } else {
            gc.setFill(Color.web("#0b0e14"));
            gc.fillRect(0, 0, width, height);
        }

        switch (state) {
            case MENU:
                renderMenuScreen();
                break;
            case PLAYING:
                renderGameplay();
                break;
            case GAME_OVER:
                renderGameOverScreen();
                break;
            case LEADERBOARD:
                renderLeaderboardScreen();
                break;
        }
    }
    private void renderMenuScreen() {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setEffect(textShadow);

        // Judul Utama (Cyan Neon) - Dibagi 2 baris agar pas di layar
        gc.setFill(Color.web("#ffffff"));
        gc.setFont(titleFont);
        gc.fillText("SPACE MISSION:", width / 2.0, height / 2.0 - 110);
        gc.fillText("MOON LANDING", width / 2.0, height / 2.0 - 75);

        // Subjudul (Putih Terang)
        gc.setFill(Color.web("#F8F8F2"));
        gc.setFont(subtitleFont);
        gc.fillText("Hindari asteroid selama mungkin!", width / 2.0, height / 2.0 - 20);
        gc.fillText("Makin lama makin sulit.", width / 2.0, height / 2.0);

        renderPilotLabel(height / 2.0 + 45);

        gc.setEffect(null);
        startButton.render(gc, hudFont);
        menuUsernameButton.render(gc, hudFont);
        menuLeaderboardButton.render(gc, hudFont);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void renderPilotLabel(double y) {
        gc.setFill(Color.web("#F1FA8C"));
        gc.setFont(subtitleFont);
        gc.fillText("PILOT: " + (username.isEmpty() ? "-" : username), width / 2.0, y);
    }

    private void renderGameplay() {
        rocket.render(gc);
        for (Asteroid asteroid : asteroids) {
            asteroid.render(gc);
        }

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setEffect(textShadow);
        gc.setFill(Color.web("#ffffff"));
        gc.setFont(hudFont);
        gc.fillText("SKOR: " + score, 20, 40);
        gc.setFont(subtitleFont);
        gc.fillText("LEVEL: " + (score / LEVEL_STEP + 1), 20, 65);
        gc.setEffect(null);
    }

    private void renderGameOverScreen() {
        for (Asteroid asteroid : asteroids) {
            asteroid.render(gc);
        }

        explosionManager.render(gc);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setEffect(textShadow);

        gc.setFill(Color.web("#FF5555"));
        gc.setFont(titleFont);
        gc.fillText("GAME OVER", width / 2.0, height / 2.0 - 30);

        gc.setFill(Color.web("#F8F8F2"));
        gc.setFont(hudFont);
        gc.fillText("Skor Akhir: " + score, width / 2.0, height / 2.0 + 15);

        gc.setFill(Color.web("#F1FA8C"));
        gc.setFont(subtitleFont);
        if (personalBest >= 0) {
            gc.fillText("Rekor kamu: " + personalBest, width / 2.0, height / 2.0 + 45);
        }
        gc.fillText(saveStatus, width / 2.0, height / 2.0 + 70);

        renderPilotLabel(height / 2.0 + 100);

        gc.setEffect(null);
        restartButton.render(gc, hudFont);
        overUsernameButton.render(gc, hudFont);
        overLeaderboardButton.render(gc, hudFont);
        overMenuButton.render(gc, hudFont);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void renderLeaderboardScreen() {
        if (leaderboardBgImg != null && !leaderboardBgImg.isError()) {
            gc.drawImage(leaderboardBgImg, 0, 0, width, height);
        } else {
            gc.setFill(Color.web("#000000", 0.6));
            gc.fillRoundRect(30, 60, width - 60, height - 120, 20, 20);
        }

        gc.setEffect(textShadow);
        if (leaderboardBgImg == null || leaderboardBgImg.isError()) {
            // Judul hanya digambar kalau tidak ada gambar background (gambar sudah punya judul sendiri)
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#F1FA8C"));
            gc.setFont(titleFont);
            gc.fillText("LEADERBOARD", width / 2.0, 120);
        }

        gc.setFont(subtitleFont);
        gc.setFill(Color.web("#8BE9FD"));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("#", LEADERBOARD_RANK_X, 175);
        gc.fillText("USERNAME", LEADERBOARD_NAME_X, 175);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("SKOR", LEADERBOARD_SCORE_RIGHT_X, 175);

        List<ScoreEntry> rows = leaderboard;
        gc.setFont(hudFont);
        for (int i = 0; i < rows.size(); i++) {
            ScoreEntry entry = rows.get(i);
            double y = LEADERBOARD_FIRST_ROW_Y + i * LEADERBOARD_ROW_HEIGHT;
            boolean isMe = entry.username().equalsIgnoreCase(username);
            gc.setFill(isMe ? Color.web("#50FA7B") : Color.web("#F8F8F2"));

            gc.setTextAlign(TextAlignment.LEFT);
            gc.fillText(String.valueOf(i + 1), LEADERBOARD_RANK_X, y);
            gc.fillText(entry.username(), LEADERBOARD_NAME_X, y);
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.fillText(String.valueOf(entry.score()), LEADERBOARD_SCORE_RIGHT_X, y);
        }

        String status = leaderboardStatus;
        if (!status.isEmpty()) {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#FF5555"));
            gc.setFont(subtitleFont);
            gc.fillText(status, width / 2.0, LEADERBOARD_FIRST_ROW_Y);
        }

        gc.setEffect(null);
        backButton.render(gc, hudFont);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public void setMoveLeft(boolean moveLeft) {
        this.moveLeft = moveLeft;
    }

    public void setMoveRight(boolean moveRight) {
        this.moveRight = moveRight;
    }

    public void startGame() {
        if (state == GameState.MENU) {
            if (username.isEmpty()) {
                promptUsername();
            }
            if (username.isEmpty()) {
                return; // pemain membatalkan input username
            }
            soundManager.playBGM();
            restartGame();
        }
    }

    public void handleClick(double mx, double my) {
        switch (state) {
            case MENU:
                if (startButton.contains(mx, my)) {
                    startGame();
                } else if (menuUsernameButton.contains(mx, my)) {
                    promptUsername();
                } else if (menuLeaderboardButton.contains(mx, my)) {
                    openLeaderboard();
                }
                break;
            case GAME_OVER:
                if (restartButton.contains(mx, my)) {
                    restartGame();
                } else if (overUsernameButton.contains(mx, my)) {
                    promptUsername();
                } else if (overLeaderboardButton.contains(mx, my)) {
                    openLeaderboard();
                } else if (overMenuButton.contains(mx, my)) {
                    state = GameState.MENU;
                }
                break;
            case LEADERBOARD:
                if (backButton.contains(mx, my)) {
                    closeLeaderboard();
                }
                break;
            default:
                break;
        }
    }

    private void promptUsername() {
        TextInputDialog dialog = new TextInputDialog(username);
        dialog.setTitle("Username");
        dialog.setHeaderText("Masukkan username pilot (maks. " + ScoreRepository.MAX_USERNAME_LENGTH + " karakter)");
        dialog.setContentText("Username:");

        Optional<String> result = dialog.showAndWait();
        result.map(ScoreRepository::sanitizeUsername)
                .filter(name -> !name.isEmpty())
                .ifPresent(name -> username = name);

        // Dialog bisa "menelan" event key-release, jadi reset supaya roket tidak jalan sendiri
        moveLeft = false;
        moveRight = false;
    }

    private void onGameOver() {
        final String player = username;
        final int finalScore = score;
        personalBest = -1;
        saveStatus = "Menyimpan skor...";

        dbExecutor.submit(() -> {
            try {
                personalBest = repository.saveScore(player, finalScore);
                saveStatus = "Skor tersimpan";
            } catch (Exception e) {
                saveStatus = "Database tidak tersambung, skor tidak tersimpan";
                System.err.println("Gagal menyimpan skor: " + e.getMessage());
            }
        });
    }

    private void openLeaderboard() {
        previousState = state;
        state = GameState.LEADERBOARD;
        leaderboard = List.of();
        leaderboardStatus = "Memuat...";

        dbExecutor.submit(() -> {
            try {
                List<ScoreEntry> rows = repository.getTopScores(LEADERBOARD_SIZE);
                leaderboard = rows;
                leaderboardStatus = rows.isEmpty() ? "Belum ada skor." : "";
            } catch (Exception e) {
                leaderboard = List.of();
                leaderboardStatus = "Database tidak tersambung.";
                System.err.println("Gagal memuat leaderboard: " + e.getMessage());
            }
        });
    }

    public void closeLeaderboard() {
        if (state == GameState.LEADERBOARD) {
            state = previousState;
        }
    }

    public GameState getState() {
        return state;
    }

    public void restartGame() {
        score = 0;
        personalBest = -1;
        saveStatus = "";
        asteroids.clear();
        explosionManager.clear();
        rocket.resetPosition(width / 2.0 - 45, height - 155);
        state = GameState.PLAYING;
    }
}