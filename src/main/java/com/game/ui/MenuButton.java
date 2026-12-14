package com.game.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Tombol kotak + teks yang digambar di atas canvas. */
// [MATERI] Pertemuan 1 - Class dan Object: cetakan untuk membuat objek MenuButton
public class MenuButton {

    private final String label;
    private final double x;
    private final double y;
    private final double width;
    private final double height;

    // [MATERI] Pertemuan 2 - Constructor: mengisi nilai awal saat objek dibuat
    public MenuButton(String label, double x, double y, double width, double height) {
        this.label = label;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public void render(GraphicsContext gc, Font font) {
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
