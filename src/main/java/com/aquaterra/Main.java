
package com.aquaterra;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        GameState state = new GameState();
        Label label = new Label("Money: $" + (int) state.getInventory().getMoney()
                + "   Tank: " + state.getAquarium().getFish().size() + "/" + state.getAquarium().getCapacity());

        StackPane root = new StackPane(label);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #7fd6ff, #0a3d62);");
        Scene scene = new Scene(root, 800, 600);

        stage.setTitle("Aquaterra");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
