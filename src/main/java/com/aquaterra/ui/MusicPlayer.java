package com.aquaterra.ui;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/** JavaFX music controls backed by a looping media player. */
public class MusicPlayer extends VBox{
    private MediaPlayer player;
    public MusicPlayer(Runnable closeAction) {
        Label title = new Label("Music Player");
        Label status = new Label("Loading music...");

        Button playButton = new Button("Play");
        Button pauseButton = new Button("Pause");
        Button stopButton = new Button("Stop");
        Button closeButton = new Button("Close");

        Label volumeLabel = new Label("Volume");
        Slider volumeSlider = new Slider(0, 100, 35);

        VBox controls = new VBox(
                playButton,
                pauseButton,
                stopButton,
                volumeLabel,
                volumeSlider
        );

        controls.setDisable(true);
        getChildren().addAll(title, status, controls, closeButton);

        closeButton.setOnAction(event -> closeAction.run());

        URL musicUrl = getClass().getResource("/music/New Look (Wii U Mii Maker Lofi Mix).mp3");

        if (musicUrl == null) {
            status.setText("Music file could not be found.");
            return;
        }

        try {
            Media media = new Media(musicUrl.toExternalForm());
            player = new MediaPlayer(media);

            player.setVolume(0.35);
            player.setCycleCount(MediaPlayer.INDEFINITE);

            player.setOnReady(() -> {
                controls.setDisable(false);
                status.setText("Ready");
            });

            player.setOnPlaying(() -> status.setText("Playing"));
            player.setOnPaused(() -> status.setText("Paused"));
            player.setOnStopped(() -> status.setText("Stopped"));

            Runnable showError = () -> {
                controls.setDisable(true);
                status.setText("Unable to play this music file.");
            };

            media.setOnError(showError);
            player.setOnError(showError);

            if (media.getError() != null || player.getError() != null) {showError.run();}

            playButton.setOnAction(event -> player.play());
            pauseButton.setOnAction(event -> player.pause());
            stopButton.setOnAction(event -> player.stop());

            volumeSlider.valueProperty().addListener((observable, oldValue, newValue) ->player.setVolume(newValue.doubleValue() / 100.0));
        } catch (MediaException exception) {
            controls.setDisable(true);
            status.setText("Unable to load this music file.");

            if (player != null) {
                player.dispose();
                player = null;
            }
        }
    }

    public void dispose() {
        if (player != null) {
            player.dispose();
            player = null;
        }
    }
}
