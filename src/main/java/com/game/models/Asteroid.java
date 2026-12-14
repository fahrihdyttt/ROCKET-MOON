package com.game.models;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// [MATERI] Pertemuan 1 - Class dan Object: cetakan untuk membuat objek Asteroid
public class Asteroid {
    private static final double COLLISION_RADIUS_RATIO = 0.372;

    private final double x;
    private double y;
    private final double speed;
    private final double size;
    private final Image image;

    // [MATERI] Pertemuan 2 - Constructor: mengisi nilai awal saat objek dibuat
    public Asteroid(double x, double y, double speed, double size, Image image) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.size = size;
        this.image = image;
    }

    public void update() {
        y += speed;
    }

    public void render(GraphicsContext gc) {
        if (image != null && !image.isError()) {
            gc.drawImage(image, x, y, size, size);
        }
    }

    public boolean collidesWith(Rocket rocket) {
        double centerX = x + size / 2.0;
        double centerY = y + size / 2.0;
        double rocketX = rocket.getCollisionX();
        double rocketY = rocket.getCollisionY();
        double closestX = Math.max(rocketX, Math.min(centerX, rocketX + rocket.getCollisionWidth()));
        double closestY = Math.max(rocketY, Math.min(centerY, rocketY + rocket.getCollisionHeight()));
        double deltaX = centerX - closestX;
        double deltaY = centerY - closestY;
        double radius = size * COLLISION_RADIUS_RATIO;

        return deltaX * deltaX + deltaY * deltaY <= radius * radius;
    }

    public double getY() { return y; }
}
