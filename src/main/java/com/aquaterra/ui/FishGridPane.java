package com.aquaterra.ui;

import com.aquaterra.GameState;
import com.aquaterra.model.Fish;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
    private static final double FISH_SIZE = 90;

    private static final String FISH_IMAGE_DIR = "/fishpictures/";

    private final GameState state;
    private final Map<String, Image> imageCache = new HashMap<>();
    private final Map<Fish, ProgressBar> hungerBars = new HashMap<>();
    private final Map<Fish, Label> hungerLabels = new HashMap<>();
    private final Map<Fish, ProgressBar> healthBars = new HashMap<>();
    private final Map<Fish, Label> healthLabels = new HashMap<>();
    private List<Fish> lastRendered = new ArrayList<>();
    private final Timeline autoRefresh;

    public FishGridPane(GameState state) {
        this.state = state;

        setHgap(20);
        setVgap(20);
        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        // Re-checks twice a second so fish that die (Timer removes them) disappear too.
        autoRefresh = new Timeline(new KeyFrame(Duration.millis(500), e -> refresh()));
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        refresh();
    }

    /**
     * Safe to call as often as you like: it only rebuilds when the fish list
     * changed.
     */
    public void refresh() {
        List<Fish> fish = state.getAquarium().getFish();

        if (!fish.equals(lastRendered)) {
            lastRendered = new ArrayList<>(fish);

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
                    String.format("Hunger: %.0f/100", hunger)
            );

            healthBars.get(currentFish).setProgress(health / 100.0);
            healthLabels.get(currentFish).setText(
                    String.format("Health: %.0f/100", health)
            );
        }
    }

    public void stop() {
        autoRefresh.stop();
    }

    private VBox createFishNode(Fish fish) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);

        Image image = loadImage(fish.getSpecies().getAvatarPath());

        if (image != null) {
            ImageView view = new ImageView(image);
            view.setFitWidth(FISH_SIZE);
            view.setFitHeight(FISH_SIZE);
            view.setPreserveRatio(true);
            box.getChildren().add(view);
        }

        Label nameLabel = new Label(fish.getName());

        Label healthLabel = new Label();
        ProgressBar healthBar = new ProgressBar(fish.getHealth() / 100.0);
        healthBar.setPrefWidth(120);

        Label hungerLabel = new Label();
        ProgressBar hungerBar = new ProgressBar(fish.getHunger() / 100.0);
        hungerBar.setPrefWidth(120);

        healthBars.put(fish, healthBar);
        healthLabels.put(fish, healthLabel);
        hungerBars.put(fish, hungerBar);
        hungerLabels.put(fish, hungerLabel);

        box.getChildren().addAll(
                nameLabel,
                healthLabel,
                healthBar,
                hungerLabel,
                hungerBar
        );

        return box;
    }

    private Image loadImage(String fileName) {
        if (imageCache.containsKey(fileName)) {
            return imageCache.get(fileName);
        }

        URL resource = getClass().getResource(FISH_IMAGE_DIR + fileName);
        Image image = (resource == null) ? null : new Image(resource.toExternalForm());
        imageCache.put(fileName, image); // caches misses too, so we don't retry every refresh
        return image;
    }
}