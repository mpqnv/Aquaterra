package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.fish.Fish;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;

/** Displays the aquarium and controls for selecting a fish to place in it. */
public class AquariumView extends Page {
    private static final double FRAME_WIDTH = 910;
    private static final double FRAME_HEIGHT = 515;

    private final GameService service;
    private final GameState state;
    private final FishGridPane fishGrid;
    private final ComboBox<Fish> fishPicker = new ComboBox<>();
    private final Label messageLabel = new Label();
    private final Timeline autoRefresh;

    /**
     * Creates the aquarium screen using the state provided by the game service.
     *
     * @param service service used to access and update the game
     */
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

        messageLabel.getStyleClass().add(Theme.PAGE_TEXT);
        messageLabel.setMinHeight(20);
        messageLabel.setPadding(new Insets(0, 8, 0, 4));

        fishPicker.setPromptText("Choose a fish");
        fishPicker.getStyleClass().add("combo-box");
        fishPicker.setMinHeight(42);
        fishPicker.setPrefHeight(42);
        fishPicker.setMinWidth(205);
        fishPicker.setPadding(new Insets(4, 14, 4, 12));
        fishPicker.setStyle("-fx-font-size: 16px;");
        fishPicker.setOnAction(event -> SoundEffects.playClick());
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
        feedButton.setMinHeight(42);
        feedButton.setPrefHeight(42);
        feedButton.setMinWidth(Region.USE_COMPUTED_SIZE);
        feedButton.setPadding(new Insets(8, 26, 8, 22));
        feedButton.setStyle("-fx-font-size: 16px;");
        feedButton.setOnAction(event -> feedSelected());

        HBox feedBar = new HBox(14, fishPicker, feedButton);
        feedBar.setAlignment(Pos.CENTER);

        VBox center = new VBox(6, tank, feedBar, messageLabel);
        center.setAlignment(Pos.TOP_CENTER);
        center.setPadding(new Insets(-65, 10, 0, 10));
        setCenter(center);

        autoRefresh = new Timeline(new KeyFrame(Duration.seconds(1), event -> refresh()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        refresh();
    }

    @Override
    public boolean showsTopCoinCounter() {
        return true;
    }

    @Override
    public void onShow() {
        refresh();
    }

    /** Stops this screen's background refresh tasks. */
    public void dispose() {
        autoRefresh.stop();
        fishGrid.stop();
    }

    private void feedSelected() {
        Fish selected = fishPicker.getValue();
        if (selected == null) {
            SoundEffects.playClick();
            messageLabel.setText("Select a fish first.");
            return;
        }
        GameService.Result result = service.feed(selected);
        if (result.success()) {
            SoundEffects.playFeed();
            messageLabel.setText(selected.getName() + " enjoyed the snack.");
        } else {
            SoundEffects.playClick();
            messageLabel.setText(formatFeedAlert(result.message()));
        }
        refresh();
    }

    private String formatFeedAlert(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Couldn't feed right now.";
        }
        if (raw.contains("not hungry")) {
            return "Already full.";
        }
        if (raw.contains("No fish food")) {
            return "Out of fish food.";
        }
        if (raw.contains("dead")) {
            return "That fish is no longer here.";
        }
        return raw;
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
    }

    private Image loadImage(String path) {
        URL resource = getClass().getResource(path);
        return resource == null ? null : new Image(resource.toExternalForm());
    }
}