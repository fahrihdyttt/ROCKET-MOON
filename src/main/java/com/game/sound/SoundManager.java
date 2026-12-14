package com.game.sound;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

// [MATERI] Pertemuan 1 - Class dan Object: cetakan untuk membuat objek SoundManager
public class SoundManager {

    private MediaPlayer bgmPlayer;
    private AudioClip explosionSound;

    // [MATERI] Pertemuan 2 - Constructor: mengisi nilai awal saat objek dibuat
    public SoundManager() {
        loadSounds();
    }

    private void loadSounds() {
        try {
            URL bgmUrl = getClass().getResource("/sounds/bgm_space.mp3");
            if (bgmUrl != null) {
                Media bgmMedia = new Media(bgmUrl.toExternalForm());
                bgmPlayer = new MediaPlayer(bgmMedia);
                bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                bgmPlayer.setVolume(0.25);
            }
        } catch (Exception e) {
            System.err.println("Info Sound: file bgm_space.mp3 belum ditambahkan ke resources/sounds.");
        }

        try {
            URL explosionUrl = getClass().getResource("/sounds/explosion.wav");
            if (explosionUrl != null) {
                explosionSound = new AudioClip(explosionUrl.toExternalForm());
                explosionSound.setVolume(0.8);
            }
        } catch (Exception e) {
            System.err.println("Info Sound: file efek suara belum ditambahkan ke resources/sounds.");
        }
    }

    public void playBGM() {
        if (bgmPlayer != null) {
            bgmPlayer.play();
        }
    }

    public void stopBGM() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
        }
    }

    public void playExplosion() {
        if (explosionSound != null) {
            explosionSound.play();
        }
    }
}
