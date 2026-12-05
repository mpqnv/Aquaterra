package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Landing page with a welcome message and a quick summary of the player's game. */
public class HomeView extends Page {
    private final GameState state;
    private final Label summary = uiFactory.label("");

    public HomeView(GameService service) {
        this.state = service.getState();

        Label title = new Label("Aquaterra");
        title.getStyleClass().add(Theme.PAGE_TITLE);

        VBox panel = new VBox(14, title, uiFactory.label("Build and care for your own aquarium."), summary);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(560, 260);
        setCenter(panel);
        refresh();
    }

    @Override
    public boolean usesLargeNav() {
        return true;
    }

    @Override
    public void onShow() {
        refresh();
    }

    private void refresh() {
        summary.setText(String.format("Coins: %.0f   Fish owned: %d   Fish food: %d",
                state.getInventory().getMoney(),
                state.getInventory().getOwnedFish().size(),
                state.getInventory().getFishFood()));
    }
}
