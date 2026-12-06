package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.model.Fish;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;

/**
 * Screen view that renders the aquarium tank, displays owned fish, and provides buttons for feeding fish.
 *
 * Extends Page.java and places a layered tank display, feeding bar, and status in the center region while inheriting bottom navigation support.
 *
 * Uses GameService to feed a selected fish and read status messages, while reading GameState for aquarium fish, tank capacity, coins, and fish food counts.
 */

public class AquariumView extends Page {
    private static final double FRAME_WIDTH = 1050;
    private static final double FRAME_HEIGHT = 675;

    private final GameService service;
    private final GameState state;
    private final FishGridPane fishGrid;
    private final ComboBox<Fish> fishPicker = new ComboBox<>();
    private final Label statsLabel = new Label();
    private final Label messageLabel = new Label();
    private final Timeline autoRefresh;

    public AquariumView(GameService service) {
        this.service = service;
        this.state = service.getState();

        double innerWidth = FRAME_WIDTH * 0.87;
        double innerHeight = FRAME_HEIGHT * 0.78;

        StackPane tank = new StackPane();
        tank.setMaxSize(FRAME_WIDTH, FRAME_HEIGHT);

        Image water = loadImage("/aquariumbackground/aquarium2.gif");
        if (water != null) {
            ImageView waterView = new ImageView(water);
            waterView.setPreserveRatio(false);
            waterView.setFitWidth(innerWidth);
            waterView.setFitHeight(innerHeight);
            Rectangle clip = new Rectangle(innerWidth, innerHeight);
            clip.setArcWidth(56);
            clip.setArcHeight(56);
            waterView.setClip(clip);
            tank.getChildren().add(waterView);
        }

        fishGrid = new FishGridPane(state);
        fishGrid.setMaxSize(innerWidth, innerHeight);
        tank.getChildren().add(fishGrid);

        Image frame = loadImage("/ui/aquariumframe.png");
        if (frame != null) {
            ImageView frameView = new ImageView(frame);
            frameView.setPreserveRatio(false);
            frameView.setFitWidth(FRAME_WIDTH);
            frameView.setFitHeight(FRAME_HEIGHT);
            frameView.setMouseTransparent(true);
            tank.getChildren().add(frameView);
        }

        statsLabel.getStyleClass().add(Theme.PAGE_TEXT);
        messageLabel.getStyleClass().add(Theme.PAGE_TEXT);

        fishPicker.setPromptText("Choose a fish");
        fishPicker.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Fish fish) {
                return fish == null ? "" : fish.getName();
            }

            @Override
            public Fish fromString(String string) {
                return null;
            }
        });

        Button feedButton = new Button("Feed");
        feedButton.getStyleClass().add(Theme.AQUA_BUTTON);
        feedButton.setOnAction(event -> feedSelected());

        HBox feedBar = new HBox(12, fishPicker, feedButton, statsLabel);
        feedBar.setAlignment(Pos.CENTER);

        VBox center = new VBox(8, tank, feedBar, messageLabel);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(10));
        setCenter(center);

        // Fish can die or hunger can change in the background, so poll lightly.
        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(1), event -> refresh()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        refresh();
    }

    @Override
    public void onShow() {
        refresh();
    }

    /** Stops background updates; call when the view is discarded. */
    public void dispose() {
        autoRefresh.stop();
        fishGrid.stop();
    }

    private void feedSelected() {
        Fish selected = fishPicker.getValue();
        if (selected == null) {
            messageLabel.setText("Choose a fish to feed.");
            return;
        }
        messageLabel.setText(service.feed(selected).message());
        refresh();
    }

    private void refresh() {
        fishGrid.refresh();

        Fish selected = fishPicker.getValue();
        var fish = state.getAquarium().getFish();
        if (!fish.equals(fishPicker.getItems())) {
            fishPicker.getItems().setAll(fish);
            if (selected != null && fish.contains(selected)) {
                fishPicker.setValue(selected);
            }
        }

        statsLabel.setText(String.format("Coins: %.0f   Fish food: %d   Fish: %d/%d",
                state.getInventory().getMoney(),
                state.getInventory().getFishFood(),
                fish.size(),
                state.getAquarium().getCapacity()));
    }

    private Image loadImage(String path) {
        URL resource = getClass().getResource(path);
        return resource == null ? null : new Image(resource.toExternalForm());
    }
}
