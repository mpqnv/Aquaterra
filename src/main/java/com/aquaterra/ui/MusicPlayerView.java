package com.aquaterra.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;

/** Hosts a shared MusicPlayer; leaving this page does not stop the music. */
public class MusicPlayerView extends Page {
    /**
     * Creates the music player page around a shared player instance.
     *
     * @param musicPlayer player component to display
     */
    public MusicPlayerView(MusicPlayer musicPlayer) {
        musicPlayer.setAlignment(Pos.CENTER);

        StackPane center = new StackPane(musicPlayer);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(12));
        setCenter(center);
    }
}