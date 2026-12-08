package com.aquaterra.ui;

import com.aquaterra.GameState;
import com.aquaterra.fish.Fish;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lays out the fish in the aquarium in a grid, filling left to right, top to
 * bottom.
 *
 * There are never gaps: the grid is rebuilt from the aquarium's fish list, and
 * the
 * list shifts down when a fish is removed, so everyone moves up into the empty
 * spot.
 */
public class FishGridPane extends GridPane {
    public static final int FISH_PER_ROW = 3;
    public static final int ROWS = 2;
    private static final double FISH_SIZE = 128;

    private static final String FISH_IMAGE_DIR = "/fishpictures/";

    private final GameState state;
    private final Map<String, Image> imageCache = new HashMap<>();
    private final Map<Fish, ProgressBar> hungerBars = new HashMap<>();
    private final Map<Fish, Label> hungerLabels = new HashMap<>();
    private final Map<Fish, ProgressBar> healthBars = new HashMap<>();
    private final Map<Fish, Label> healthLabels = new HashMap<>();
    private List<Fish> lastRendered = List.of();
    private final Timeline autoRefresh;

    /**
     * Creates a grid that displays fish from the given game state.
     *
     * @param state game state providing aquarium contents
     */
    public FishGridPane(GameState state) {
        this.state = state;

        setHgap(16);
        setVgap(12);
        setPadding(new Insets(12));
        setAlignment(Pos.CENTER);

        autoRefresh = new Timeline(new KeyFrame(Duration.millis(500), e -> refresh()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        refresh();
    }

    /**
     * Safe to call as often as you like: it only rebuilds when the fish list
     * changed, while updating live stats on every refresh.
     */
    public void refresh() {
        List<Fish> fish = List.copyOf(state.getAquarium().getFish());

        if (!fish.equals(lastRendered)) {
            lastRendered = fish;

            getChildren().clear();
            hungerBars.clear();
            hungerLabels.clear();
            healthBars.clear();
            healthLabels.clear();

            int maxShown = FISH_PER_ROW * ROWS;

            for (int i = 0; i < fish.size() && i < maxShown; i++) {
                int column = i % FISH_PER_ROW;
                int row = i / FISH_PER_ROW;

                add(createFishNode(fish.get(i)), column, row);
            }
        }

        for (Fish currentFish : hungerBars.keySet()) {
            double hunger = currentFish.getHunger();
            double health = currentFish.getHealth();

            hungerBars.get(currentFish).setProgress(hunger / 100.0);
            hungerLabels.get(currentFish).setText(
                    String.format("Hunger %.0f%%", hunger)
            );

            healthBars.get(currentFish).setProgress(health / 100.0);
            healthLabels.get(currentFish).setText(
                    String.format("Health %.0f%%", health)
            );
        }
    }

    /** Stops the background refresh timeline when the aquarium view is disposed. */
    public void stop() {
        autoRefresh.stop();
    }

    private VBox createFishNode(Fish fish) {
        VBox box = new VBox(3);
        box.setAlignment(Pos.CENTER);
        box.setPickOnBounds(true);

        Image image = loadFishImage(fish);

        if (image != null) {
            ImageView view = new ImageView(image);
            view.setFitWidth(FISH_SIZE);
            view.setFitHeight(FISH_SIZE);
            view.setPreserveRatio(true);
            box.getChildren().add(view);
        }

        Label nameLabel = uiFactory.label(fish.getName());
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label healthLabel = uiFactory.label("");
        healthLabel.setStyle("-fx-font-size: 11px;");
        ProgressBar healthBar = new ProgressBar(fish.getHealth() / 100.0);
        healthBar.setPrefWidth(84);
        healthBar.setPrefHeight(7);

        Label hungerLabel = uiFactory.label("");
        hungerLabel.setStyle("-fx-font-size: 11px;");
        ProgressBar hungerBar = new ProgressBar(fish.getHunger() / 100.0);
        hungerBar.setPrefWidth(84);
        hungerBar.setPrefHeight(7);

        healthBars.put(fish, healthBar);
        healthLabels.put(fish, healthLabel);
        hungerBars.put(fish, hungerBar);
        hungerLabels.put(fish, hungerLabel);

        VBox statsBox = new VBox(
                2,
                healthLabel,
                healthBar,
                hungerLabel,
                hungerBar
        );
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(4, 6, 4, 6));
        statsBox.setMaxWidth(96);
        statsBox.setStyle("-fx-background-color: rgba(8, 56, 82, 0.72); -fx-background-radius: 8;");
        statsBox.visibleProperty().bind(box.hoverProperty());

        box.getChildren().addAll(nameLabel, statsBox);

        return box;
    }

    /** Resolves the animated GIF under /fishpictures/ for the given fish. */
    private Image loadFishImage(Fish fish) {
        String avatarPath = fish.getSpecies().getAvatarPath();
        if (avatarPath != null && !avatarPath.isBlank()) {
            String fileName = avatarPath.substring(avatarPath.lastIndexOf('/') + 1);
            Image fromAvatar = loadImage(fileName);
            if (fromAvatar != null) {
                return fromAvatar;
            }
        }

        String normalized = fish.getSpecies().toString()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        return loadImage(normalized + ".gif");
    }

    private Image loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }

        URL resource = getClass().getResource(FISH_IMAGE_DIR + fileName);
        Image image = (resource == null) ? null : new Image(resource.toExternalForm());
        imageCache.put(fileName, image);
        return image;
    }
}