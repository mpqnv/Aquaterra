package com.aquaterra.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * Renders the /ui/mPlayer.png device graphic and maps clickable hotspot regions over its printed controls.
 */
public class MusicPlayer extends StackPane {
    private static final double PLAYER_WIDTH = 720;
    private static final double PLAYER_HEIGHT = 640;

    private static final double PAUSE_PLAY_X = 114;
    private static final double PAUSE_PLAY_Y = 310;
    private static final double NEXT_X = 126;
    private static final double NEXT_Y = 368;
    private static final double PREV_X = 152;
    private static final double PREV_Y = 424;

    private static final double VOL_UP_X = 602;
    private static final double VOL_UP_Y = 285;
    private static final double VOL_DOWN_X = 594;
    private static final double VOL_DOWN_Y = 358;

    private static final double CLOSE_X = 636;
    private static final double CLOSE_Y = 148;

    private static final double STATUS_X = 212;
    private static final double STATUS_Y = 218;
    private static final double STATUS_W = 296;
    private static final double STATUS_H = 116;

    private MediaPlayer player;
    private double volume = 0.35;

    /**
     * Creates the music player interface with an action for closing it.
     *
     * @param closeAction action to run when the close hotspot is selected
     */
    public MusicPlayer(Runnable closeAction) {
        setAlignment(Pos.CENTER);
        setPrefSize(PLAYER_WIDTH, PLAYER_HEIGHT);
        setMaxSize(PLAYER_WIDTH, PLAYER_HEIGHT);

        Pane deviceLayer = new Pane();
        deviceLayer.setPrefSize(PLAYER_WIDTH, PLAYER_HEIGHT);
        deviceLayer.setMinSize(PLAYER_WIDTH, PLAYER_HEIGHT);
        deviceLayer.setMaxSize(PLAYER_WIDTH, PLAYER_HEIGHT);

        URL imageUrl = getClass().getResource("/ui/mPlayer.png");
        if (imageUrl != null) {
            ImageView playerView = new ImageView(new Image(imageUrl.toExternalForm()));
            playerView.setFitWidth(PLAYER_WIDTH);
            playerView.setFitHeight(PLAYER_HEIGHT);
            playerView.setPreserveRatio(true);
            deviceLayer.getChildren().add(playerView);
        }

        Label status = new Label("Loading music...");
        status.getStyleClass().add(Theme.PAGE_TEXT);
        status.setWrapText(true);
        status.setAlignment(Pos.CENTER);
        status.setLayoutX(STATUS_X);
        status.setLayoutY(STATUS_Y);
        status.setPrefSize(STATUS_W, STATUS_H);
        status.setMouseTransparent(true);

        Button pausePlayBtn = hotspot(42, 42, PAUSE_PLAY_X, PAUSE_PLAY_Y, () -> {
            if (player == null) {
                return;
            }
            if (player.getStatus() == MediaPlayer.Status.PLAYING) {
                player.pause();
            } else {
                player.play();
            }
        });

        Button nextBtn = hotspot(42, 42, NEXT_X, NEXT_Y, () -> {
            if (player != null) {
                player.stop();
                player.play();
            }
        });

        Button prevBtn = hotspot(42, 42, PREV_X, PREV_Y, () -> {
            if (player != null) {
                player.seek(javafx.util.Duration.ZERO);
                player.play();
            }
        });

        Button volUpBtn = hotspot(42, 42, VOL_UP_X, VOL_UP_Y, () -> {
            volume = Math.min(1.0, volume + 0.1);
            if (player != null) {
                player.setVolume(volume);
            }
            status.setText("Volume: " + Math.round(volume * 100) + "%");
        });

        Button volDownBtn = hotspot(42, 42, VOL_DOWN_X, VOL_DOWN_Y, () -> {
            volume = Math.max(0.0, volume - 0.1);
            if (player != null) {
                player.setVolume(volume);
            }
            status.setText("Volume: " + Math.round(volume * 100) + "%");
        });

        Button closeBtn = hotspot(34, 34, CLOSE_X, CLOSE_Y, closeAction);

        deviceLayer.getChildren().addAll(status, pausePlayBtn, nextBtn, prevBtn, volUpBtn, volDownBtn, closeBtn);
        getChildren().add(deviceLayer);

        URL musicUrl = getClass().getResource("/music/New Look (Wii U Mii Maker Lofi Mix).mp3");
        if (musicUrl == null) {
            status.setText("Music file could not be found.");
            return;
        }

        try {
            Media media = new Media(musicUrl.toExternalForm());
            player = new MediaPlayer(media);
            player.setVolume(volume);
            player.setCycleCount(MediaPlayer.INDEFINITE);

            player.setOnReady(() -> status.setText("Ready"));
            player.setOnPlaying(() -> status.setText("Playing"));
            player.setOnPaused(() -> status.setText("Paused"));
            player.setOnStopped(() -> status.setText("Stopped"));

            Runnable showError = () -> status.setText("Unable to play this music file.");
            media.setOnError(showError);
            player.setOnError(showError);

            if (media.getError() != null || player.getError() != null) {
                showError.run();
            }
        } catch (MediaException exception) {
            status.setText("Unable to load this music file.");
            if (player != null) {
                player.dispose();
                player = null;
            }
        }
    }

    /** Creates an invisible coordinate-positioned button hotspot over the player artwork. */
    private Button hotspot(double width, double height, double x, double y, Runnable action) {
        Button button = new Button();
        button.setPrefSize(width, height);
        button.setMinSize(width, height);
        button.setMaxSize(width, height);
        button.setLayoutX(x);
        button.setLayoutY(y);
        button.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand;");
        button.setOnAction(event -> {
            SoundEffects.playClick();
            action.run();
        });
        return button;
    }

    /** Releases underlying media player resources when shutting down. */
    public void dispose() {
        if (player != null) {
            player.dispose();
            player = null;
        }
    }
}