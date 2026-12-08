package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Landing page with a welcome message and a quick summary of the player's game. */
public class HomeView extends Page {
    private final GameState state;
    private final Label fishLabel = uiFactory.label("");
    private final Label foodLabel = uiFactory.label("");

    /**
     * Creates the home screen for the supplied game service.
     *
     * @param service service providing the shared game state
     */
    public HomeView(GameService service) {
        this.state = service.getState();

        Label title = new Label("Aquaterra");
        title.getStyleClass().add(Theme.PAGE_TITLE);

        HBox stats = new HBox(24,
                statItem("/ui/aquariumbutton.png", fishLabel),
                statItem("/ui/bowl.png", foodLabel));
        stats.setAlignment(Pos.CENTER);

        VBox panel = new VBox(16, title, uiFactory.label("Build and care for your own aquarium."), stats);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(600, 280);
        setCenter(panel);
        refresh();
    }

    /** Uses larger navigation buttons on the home screen. */
    @Override
    public boolean usesLargeNav() {
        return true;
    }

    @Override
    public boolean showsTopCoinCounter() {
        return true;
    }

    @Override
    public void onShow() {
        refresh();
    }

    @Override
    public void refreshCounters() {
        refresh();
    }

    private HBox statItem(String iconPath, Label valueLabel) {
        HBox item = new HBox(8, uiFactory.iconView(iconPath, 24), valueLabel);
        item.setAlignment(Pos.CENTER);
        return item;
    }

    private void refresh() {
        fishLabel.setText("Fish: " + state.getInventory().getOwnedFish().size());
        foodLabel.setText("Food: " + state.getInventory().getFishFood());
    }
}