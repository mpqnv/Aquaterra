package com.aquaterra.ui;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.net.URL;

/** Plays UI sound effects, ambient background audio, and startup audio. */
public final class SoundEffects {
    private static final AudioClip CLICK = loadClip("/sounds/click2.wav");
    private static final AudioClip FEED = loadClip("/sounds/feed.mp3");
    private static MediaPlayer bootupPlayer;
    private static MediaPlayer ambientPlayer;

    private SoundEffects() {
    }

    /** Plays the startup sound effect when its resource is available. */
    public static void playBootup() {
        URL resource = SoundEffects.class.getResource("/sounds/bootup.mp3");
        if (resource == null) {
            return;
        }
        if (bootupPlayer != null) {
            bootupPlayer.dispose();
        }
        bootupPlayer = new MediaPlayer(new Media(resource.toExternalForm()));
        bootupPlayer.setVolume(0.5);
        bootupPlayer.setOnEndOfMedia(() -> {
            bootupPlayer.dispose();
            bootupPlayer = null;
        });
        bootupPlayer.seek(Duration.ZERO);
        bootupPlayer.play();
    }

    /** Starts looping the ambient underwater background track. */
    public static void startAmbient() {
        URL resource = SoundEffects.class.getResource("/sounds/underwater.wav");
        if (resource == null) {
            return;
        }
        if (ambientPlayer == null) {
            ambientPlayer = new MediaPlayer(new Media(resource.toExternalForm()));
            ambientPlayer.setVolume(0.25);
            ambientPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        }
        if (ambientPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            ambientPlayer.play();
        }
    }

    /** Stops and disposes the ambient background track. */
    public static void stopAmbient() {
        if (ambientPlayer != null) {
            ambientPlayer.stop();
            ambientPlayer.dispose();
            ambientPlayer = null;
        }
    }

    /** Plays the standard button click sound. */
    public static void playClick() {
        if (CLICK != null) {
            CLICK.play(0.5);
        }
    }

    /** Plays the fish-feeding sound effect. */
    public static void playFeed() {
        if (FEED != null) {
            FEED.play(0.65);
        }
    }

    private static AudioClip loadClip(String path) {
        URL resource = SoundEffects.class.getResource(path);
        return resource == null ? null : new AudioClip(resource.toExternalForm());
    }
}