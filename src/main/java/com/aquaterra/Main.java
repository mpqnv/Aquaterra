package com.aquaterra;

import com.aquaterra.ui.SceneNavigator;
import com.aquaterra.ui.Theme;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.file.Path;

/** JavaFX application entry point that initializes and starts the Aquaterra game. */
public class Main extends Application {
    private GameState gameState;
    private Timer gameTimer;
    private SceneNavigator navigator;
    private final SaveService saveService = new SaveService(Path.of("save.json"));

    /**
     * Initializes the game state, screens, and recurring game timer.
     *
     * @param stage primary JavaFX window
     * @throws IOException if startup fails due to an I/O error
     */
    @Override
    public void start(Stage stage) throws IOException {
        gameState = saveService.loadOrNew();
        gameTimer = new Timer(gameState);
        navigator = new SceneNavigator(new GameService(gameState));

        Scene scene = new Scene(navigator.getRoot(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource(Theme.STYLESHEET).toExternalForm());
        stage.setTitle("Aquaterra");
        stage.setScene(scene);
        stage.show();

        navigator.showHome();
        gameTimer.start();
    }

    /**
     * Stops game activity and saves the current state when available.
     *
     * @throws IOException if saving the game state fails
     */
    @Override
    public void stop() throws IOException{
        gameTimer.stop();
        navigator.dispose();

        if (gameState != null) {
            saveService.save(gameState);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
