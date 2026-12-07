package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.model.Equipment;
import com.aquaterra.model.Fish;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Screen view that lists owned fish and equipment with controls to move, sell, or install items.
 *
 * Extends Page.java and places a scrollable inventory panel in the center region while inheriting bottom navigation support. Uses uiFactory and Theme styles to build rows and action buttons for each Fish and Equipment item.
 *
 * Reads coins, fish food, and owned items from GameState, and calls GameService to move fish to the aquarium, sell fish, or install equipment while refreshing on show and after actions.
 */
public class InventoryView extends Page {
    private final GameService service;
    private final GameState state;
    private final VBox list = new VBox(10);
    private final Label statsLabel = uiFactory.label("");
    private final Label messageLabel = uiFactory.label("");

    public InventoryView(GameService service) {
        this.service = service;
        this.state = service.getState();

        Label title = new Label("Inventory");
        title.getStyleClass().add(Theme.PAGE_TITLE);

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox panel = new VBox(12, title, statsLabel, scroll, messageLabel);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setMaxSize(760, 560);
        setCenter(panel);
        refresh();
    }

    @Override
    public void onShow() {
        refresh();
    }

    private void refresh() {
        statsLabel.setText(String.format("Coins: %.0f   Fish food: %d",
                state.getInventory().getMoney(), state.getInventory().getFishFood()));
        list.getChildren().clear();

        if (state.getInventory().getOwnedFish().isEmpty() && state.getInventory().getOwnedEquipment().isEmpty()) {
            list.getChildren().add(uiFactory.label("Nothing here yet. Visit the shop!"));
        }

        for (Fish fish : state.getInventory().getOwnedFish()) {
            Button move = uiFactory.button("Add to tank", () -> run(service.moveToAquarium(fish).message()));
            move.setDisable(fish.getInAquarium());
            Button sell = uiFactory.button("Sell", () -> run(service.sellFish(fish).message()));
            String where = fish.getInAquarium() ? "in tank" : "in storage";
            list.getChildren().add(row(fish.getName() + " (" + where + ")", move, sell));
        }
        for (Equipment equipment : state.getInventory().getOwnedEquipment()) {
            Button install = uiFactory.button("Install", () -> run(service.placeEquipment(equipment).message()));
            list.getChildren().add(row(equipment.getName(), install));
        }
    }

    private HBox row(String text, Button... buttons) {
        HBox row = new HBox(10, uiFactory.label(text));
        row.getChildren().addAll(buttons);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void run(String message) {
        messageLabel.setText(message);
        refresh();
    }
}
