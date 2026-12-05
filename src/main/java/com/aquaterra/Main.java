package com.aquaterra;

import com.aquaterra.ui.FishGridPane;
import com.aquaterra.model.Fish;
import com.aquaterra.model.FishFactory;
import com.aquaterra.model.FishSpecies;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {
    private GameState gameState;
    private Timer gameTimer;
    private MediaPlayer ambientWaterPlayer;

    @Override
    public void start(Stage stage) {

        gameState = new GameState();
        gameTimer = new Timer(gameState);

        playBootupSound();
        playWaterSound();

        ImageView background = new ImageView(loadImage("/aquariumbackground/seabackground.JPG"));
        background.setPreserveRatio(false);

        double frameWidth = 1050;
        double frameHeight = 675;
        // Match the GIF dimensions to the opening inside the aquarium frame.
        double innerWidth = frameWidth * 0.87;
        double innerHeight = frameHeight * 0.78;

        ImageView fishGifView = new ImageView(loadImage("/aquariumbackground/aquarium2.gif"));
        fishGifView.setPreserveRatio(false);
        fishGifView.setFitWidth(innerWidth);
        fishGifView.setFitHeight(innerHeight);

        Rectangle clip = new Rectangle(innerWidth, innerHeight);
        clip.setArcWidth(56);
        clip.setArcHeight(56);
        fishGifView.setClip(clip);

        ImageView frameOverlay = new ImageView(loadImage("/ui/aquariumframe.png"));
        frameOverlay.setPreserveRatio(false);
        frameOverlay.setFitWidth(frameWidth);
        frameOverlay.setFitHeight(frameHeight);
        frameOverlay.setMouseTransparent(true);

        FishGridPane fishGrid = new FishGridPane(gameState);
        fishGrid.setMaxSize(innerWidth, innerHeight);

        StackPane tankContainer = new StackPane(fishGifView, fishGrid, frameOverlay);
        tankContainer.setMaxSize(frameWidth, frameHeight);
        tankContainer.setStyle("-fx-background-color: transparent;");

        double buttonSize = 120;
        Button aquariumButton = createIconButton("/ui/aquariumbutton.png", buttonSize);
        Button inventoryButton = createIconButton("/ui/inventorybutton.png", buttonSize);
        Button shoppingCartButton = createIconButton("/ui/shoppingcart.png", buttonSize);
        Button musicPlayerButton = createIconButton("/ui/musicplayer.png", buttonSize);

        aquariumButton.setOnAction(e -> {
        });
        inventoryButton.setOnAction(e -> {
        });
        shoppingCartButton.setOnAction(e -> {
        });
        musicPlayerButton.setOnAction(e -> {
        });

        HBox buttonBar = new HBox(18, aquariumButton, inventoryButton, shoppingCartButton, musicPlayerButton);
        buttonBar.setAlignment(Pos.CENTER);
        VBox.setMargin(buttonBar, new Insets(35, 0, 0, 0));

        VBox centerLayout = new VBox(8, tankContainer, buttonBar);
        centerLayout.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(background, centerLayout);
        StackPane.setAlignment(centerLayout, Pos.CENTER);

        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        Scene scene = new Scene(root);
        stage.setTitle("Aquaterra");
        stage.setFullScreen(true);
        stage.setScene(scene);
        stage.show();

        addTestFish(3);

        gameTimer.start();
    }

    private void addTestFish(int count) {
        for (int i = 0; i < count; i++) {
            Fish fish = FishFactory.createRandomFish();
            fish.setHunger(100);
            gameState.getInventory().addProduct(fish);
            gameState.getAquarium().addFish(fish);
        }
    }

    private void playWaterSound() {
        URL waterUrl = getClass().getResource("/sounds/underwater.wav");
        if (waterUrl == null) {
            return;
        }
        ambientWaterPlayer = new MediaPlayer(new Media(waterUrl.toExternalForm()));
        ambientWaterPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        ambientWaterPlayer.setVolume(0.35);
        ambientWaterPlayer.play();
    }

    private void playBootupSound() {
        URL soundUrl = getClass().getResource("/sounds/bootup.mp3");
        if (soundUrl == null) {
            return;
        }
        Media media = new Media(soundUrl.toExternalForm());
        MediaPlayer player = new MediaPlayer(media);
        player.setOnEndOfMedia(player::dispose);
        player.play();
    }

    private void playClickSound() {
        URL soundUrl = getClass().getResource("/sounds/click2.wav");
        if (soundUrl == null) {
            return;
        }
        Media media = new Media(soundUrl.toExternalForm());
        MediaPlayer player = new MediaPlayer(media);
        player.setOnEndOfMedia(player::dispose);
        player.play();
    }

    private Button createIconButton(String resourcePath, double size) {
        ImageView icon = new ImageView(loadImage(resourcePath));
        icon.setFitWidth(size);
        icon.setFitHeight(size);
        icon.setPreserveRatio(true);

        ColorAdjust buttonTint = new ColorAdjust();
        buttonTint.setHue(-0.08);
        buttonTint.setBrightness(-0.2);

        ColorAdjust hover = new ColorAdjust();
        buttonTint.setHue(-0.08);
        hover.setBrightness(0);

        Button button = new Button();
        button.setGraphic(icon);
        icon.setEffect(buttonTint);
        button.setPrefSize(size, size);
        button.setMinSize(size, size);
        button.setMaxSize(size, size);
        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-padding: 0;" +
                        "-fx-cursor: hand;");

        button.setOnMouseEntered(e -> icon.setEffect(hover));
        button.setOnMouseExited(e -> icon.setEffect(buttonTint));

        button.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                playClickSound();
            }
        });

        return button;
    }

    private Image loadImage(String path) {
        URL resource = getClass().getResource(path);
        if (resource == null) {
            throw new IllegalStateException("Could not find resource: " + path);
        }
        return new Image(resource.toExternalForm());
    }

    @Override
    public void stop() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        if (ambientWaterPlayer != null) {
            ambientWaterPlayer.stop();
            ambientWaterPlayer.dispose();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}