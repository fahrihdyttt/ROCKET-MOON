package com.game.models;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AsteroidTest {

    @Test
    public void doesNotCollideWithRectangleCornerOutsideAsteroidCircle() {
        Asteroid asteroid = new Asteroid(0, 0, 0, 100, null);
        Rocket rocket = new Rocket(60, 60, 90, 135, 600, null);

        assertFalse(asteroid.collidesWith(rocket));
    }

    @Test
    public void collidesWhenRocketRectangleReachesAsteroidCircle() {
        Asteroid asteroid = new Asteroid(0, 0, 0, 100, null);
        Rocket rocket = new Rocket(55, 55, 90, 135, 600, null);

        assertTrue(asteroid.collidesWith(rocket));
    }

    @Test
    public void doesNotCollideWithTransparentRocketMargin() {
        Asteroid asteroid = new Asteroid(0, 0, 0, 15, null);
        Rocket rocket = new Rocket(0, 0, 90, 135, 600, null);

        assertFalse(asteroid.collidesWith(rocket));
    }
}
