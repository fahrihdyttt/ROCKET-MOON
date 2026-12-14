package com.game;

import com.game.models.Rocket;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

// [MATERI] Pertemuan 3 - Inheritance: RocketGame mewarisi Application (abstract class bawaan JavaFX)
public class RocketGame extends Application {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 800;

    /** (non-Javadoc)
     * @see javafx.application.Application#start(javafx.stage.Stage)
     */
    // [MATERI] Pertemuan 4 - Polimorfisme (overriding) method start() milik Application
    @Override
    public void start(Stage primaryStage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Image rocketImg = loadImage("/assets/rocket.jpg");
        Image asteroidImg = loadImage("/assets/asteroid.png");
        Image spaceBgImg = loadImage("/assets/space_bg.jpg");

        Rocket rocket = new Rocket(WIDTH / 2.0 - 30, HEIGHT - 120, 100, 150, WIDTH, rocketImg);
        GameLoop gameLoop = new GameLoop(gc, WIDTH, HEIGHT, rocket, asteroidImg, spaceBgImg);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // [MATERI] Lambda Expression: aksi untuk event keyboard dan mouse
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.LEFT || e.getCode() == KeyCode.A) {
                gameLoop.setMoveLeft(true);
            }
            if (e.getCode() == KeyCode.RIGHT || e.getCode() == KeyCode.D) {
                gameLoop.setMoveRight(true);
            }

            if (e.getCode() == KeyCode.ENTER) {
                gameLoop.startGame();
            }
            if (e.getCode() == KeyCode.R) {
                if (gameLoop.getState() == GameState.GAME_OVER) {
                    gameLoop.restartGame();
                }
            }
            if (e.getCode() == KeyCode.Q) {
                if (gameLoop.getState() == GameState.MENU || gameLoop.getState() == GameState.GAME_OVER) {
                    gameLoop.quitGame();
                }
            }
            if (e.getCode() == KeyCode.ESCAPE) {
                gameLoop.closeLeaderboard();
            }
        });

        scene.setOnMouseClicked(e -> gameLoop.handleClick(e.getX(), e.getY()));

        scene.setOnKeyReleased(e -> {
            if (e.getCode() == KeyCode.LEFT || e.getCode() == KeyCode.A) {
                gameLoop.setMoveLeft(false);
            }
            if (e.getCode() == KeyCode.RIGHT || e.getCode() == KeyCode.D) {
                gameLoop.setMoveRight(false);
            }
        });

        gameLoop.start();

        primaryStage.setTitle("Space Mission: Moon Landing");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(e -> gameLoop.quitGame());
        primaryStage.show();
    }

    private Image loadImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }

        try (var input = getClass().getResourceAsStream(path)) {
            if (input == null) {
                System.err.println("Gagal memuat gambar: " + path + " (resource tidak ditemukan)");
                return null;
            }
            return new Image(input);
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar: " + path + " -> " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
