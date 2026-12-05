package com.aquaterra;

import com.aquaterra.model.Fish;
import com.aquaterra.model.FishFactory;
import com.aquaterra.ui.SceneNavigator;
import com.aquaterra.ui.Theme;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private GameState gameState;
    private Timer gameTimer;
    private SceneNavigator navigator;

    @Override
    public void start(Stage stage) {
        gameState = new GameState();
        gameTimer = new Timer(gameState);
        navigator = new SceneNavigator(new GameService(gameState));

        for (int i = 0; i < 3; i++) {
            Fish fish = FishFactory.createRandomFish();
            gameState.getInventory().addProduct(fish);
            gameState.getAquarium().addFish(fish);
        }

        Scene scene = new Scene(navigator.getRoot(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource(Theme.STYLESHEET).toExternalForm());
        stage.setTitle("Aquaterra");
        stage.setScene(scene);
        stage.show();

        navigator.showHome();
        gameTimer.start();
    }

    @Override
    public void stop() {
        gameTimer.stop();
        navigator.dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
