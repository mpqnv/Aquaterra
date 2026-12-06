package com.aquaterra.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;

/** Hosts a shared MusicPlayer; leaving this page does not stop the music. */
public class MusicPlayerView extends Page {
    public MusicPlayerView(MusicPlayer musicPlayer) {
        musicPlayer.setSpacing(12);
        musicPlayer.setAlignment(Pos.CENTER);
        musicPlayer.setPadding(new Insets(20));
        musicPlayer.setMaxWidth(320);

        StackPane center = new StackPane(musicPlayer);
        center.setPadding(new Insets(20));
        setCenter(center);
    }
}
