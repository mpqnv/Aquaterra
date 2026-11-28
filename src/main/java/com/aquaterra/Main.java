
package com.aquaterra;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.aquaterra.model.Fish;
import com.aquaterra.model.FishSpecies;

public class Main extends Application {
    private GameState gameState;
    private Timer gameTimer;

    @Override
    public void start(Stage stage) {
        var resource = getClass().getResource("/aquariumbackground/aquarium2.gif");
        if (resource == null) {
            throw new IllegalStateException("Could not find /aquariumbackground/aquarium.gif");
        }

        Image gif = new Image(resource.toExternalForm());
        ImageView background = new ImageView(gif);
        background.setPreserveRatio(false);

        StackPane root = new StackPane(background);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Aquaterra");
        stage.setScene(scene);
        stage.show();

        gameState = new GameState();
        gameTimer = new Timer(gameState);

        Fish testFish = new Fish("test-1", FishSpecies.SHARK);

        testFish.setHunger(10);

        gameState.getInventory().addProduct(testFish);
        gameState.getAquarium().addFish(testFish);

        gameTimer.start();
    }

    @Override 
    public void stop() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}