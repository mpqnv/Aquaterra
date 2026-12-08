package com.aquaterra.ui;

import java.net.URL;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Builds consistently styled JavaFX controls and UI elements. */
public class uiFactory {
    /**
     * Creates a styled button that runs an action when clicked.
     *
     * @param text button label
     * @param action action to run when the button is clicked
     * @return configured button
     */
    public static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(Theme.AQUA_BUTTON);
        button.setOnAction(event -> {
            SoundEffects.playClick();
            action.run();
        });
        return button;
    }

    /**
     * Creates a styled button displaying an image when the resource is available.
     *
     * @param imagePath classpath path to the button image
     * @param width displayed image width
     * @param height displayed image height
     * @param action action to run when the button is clicked
     * @return configured image button
     */
    public static Button imageButton(String imagePath, double width, double height, Runnable action) {
        Button button = new Button();
        Image image = loadImage(imagePath);
        if (image != null) {
            ImageView icon = new ImageView(image);
            icon.setFitWidth(width);
            icon.setFitHeight(height);
            icon.setPreserveRatio(true);
            button.setGraphic(icon);
        }
        button.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        button.setOnAction(event -> {
            SoundEffects.playClick();
            action.run();
        });
        return button;
    }

    /**
     * Creates an image view for a classpath resource.
     *
     * @param imagePath classpath path to the image
     * @param size width and height of the image view
     * @return configured image view, empty if the resource is unavailable
     */
    public static ImageView iconView(String imagePath, double size) {
        Image image = loadImage(imagePath);
        if (image == null) {
            return new ImageView();
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }

    /**
     * Creates a label using the shared page text style.
     *
     * @param text label text
     * @return configured label
     */
    public static Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add(Theme.PAGE_TEXT);
        return label;
    }

    private static Image loadImage(String path) {
        URL resource = uiFactory.class.getResource(path);
        return resource == null ? null : new Image(resource.toExternalForm());
    }
}