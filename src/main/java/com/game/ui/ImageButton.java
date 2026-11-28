package com.game.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * Tombol di atas canvas. Kalau file gambarnya ada, gambar dipakai apa adanya;
 * kalau belum ada, tombol digambar otomatis (kotak + teks) sebagai placeholder.
 */
public class ImageButton {

    private final String label;
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final Image image;

    public ImageButton(String label, double x, double y, double width, double height, Image image) {
        this.label = label;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.image = image;
    }

    /** Memuat gambar dari resources. Mengembalikan null kalau file belum ada. */
    public static Image loadImage(String path) {
        try (var input = ImageButton.class.getResourceAsStream(path)) {
            return input == null ? null : new Image(input);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public void render(GraphicsContext gc, Font font) {
        if (image != null && !image.isError()) {
            gc.drawImage(image, x, y, width, height);
            return;
        }

        gc.setFill(Color.web("#1E2233", 0.85));
        gc.fillRoundRect(x, y, width, height, 12, 12);
        gc.setStroke(Color.web("#50FA7B"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, width, height, 12, 12);

        gc.setFill(Color.web("#F8F8F2"));
        gc.setFont(font);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(label, x + width / 2.0, y + height / 2.0);
        gc.setTextBaseline(VPos.BASELINE);
        gc.setTextAlign(TextAlignment.LEFT);
    }
}
