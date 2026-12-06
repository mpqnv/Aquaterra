package com.aquaterra.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Creates commonly styled buttons and labels used by the game screens. */
public class uiFactory {
    public static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(Theme.AQUA_BUTTON);
        button.setOnAction(event -> action.run());
        return button;
    }

    public static Label label(String text) {
        Label label = new Label(text);
        label.getStyleClass().add(Theme.PAGE_TEXT);
        return label;
    }
}
