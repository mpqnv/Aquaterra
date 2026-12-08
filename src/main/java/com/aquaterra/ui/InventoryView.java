package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.fish.Fish;
import com.aquaterra.model.Equipment;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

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
    private final VBox listContainer = new VBox(10);
    private final Label statusLabel = new Label();

    /**
     * Creates the inventory screen for the supplied game service.
     *
     * @param service service used to access and update the game
     */
    public InventoryView(GameService service) {
        this.service = service;
        this.state = service.getState();

        Label titleLabel = new Label("Inventory");
        titleLabel.getStyleClass().add(Theme.PAGE_TITLE);
        titleLabel.setPadding(new Insets(2, 12, 2, 2));

        HBox header = new HBox(16, titleLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        listContainer.setPadding(new Insets(6));

        ScrollPane scrollPane = new ScrollPane(listContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(245);
        scrollPane.setMaxHeight(260);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        statusLabel.getStyleClass().add(Theme.PAGE_TEXT);
        statusLabel.setPadding(new Insets(0, 8, 0, 2));

        VBox panel = new VBox(12, header, scrollPane, statusLabel);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setPadding(new Insets(20, 26, 18, 26));
        panel.setMaxWidth(760);
        panel.setMaxHeight(400);

        VBox center = new VBox(panel);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(6, 24, 28, 24));
        setCenter(center);

        refresh();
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

    private void refresh() {
        listContainer.getChildren().clear();

        List<Fish> ownedFish = state.getInventory().getOwnedFish();
        List<Equipment> ownedEquipment = state.getInventory().getOwnedEquipment();

        if (ownedFish.isEmpty() && ownedEquipment.isEmpty()) {
            Label empty = new Label("Your inventory is empty.");
            empty.getStyleClass().add(Theme.PAGE_TEXT);
            empty.setPadding(new Insets(0, 8, 0, 2));
            listContainer.getChildren().add(empty);
            return;
        }

        for (Fish fish : ownedFish) {
            boolean inTank = fish.getInAquarium();
            String labelText = fish.getName() + (inTank ? " (in tank)" : "");
            Label itemLabel = new Label(labelText);
            itemLabel.getStyleClass().add(Theme.PAGE_TEXT);
            itemLabel.setPadding(new Insets(0, 10, 0, 2));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button addButton = new Button("Add to tank");
            addButton.getStyleClass().add(Theme.AQUA_BUTTON);
            addButton.setMinWidth(Region.USE_COMPUTED_SIZE);
            addButton.setPadding(new Insets(6, 18, 6, 16));
            addButton.setDisable(inTank || state.getAquarium().getFish().size() >= state.getAquarium().getCapacity());
            addButton.setOnAction(event -> {
                SoundEffects.playClick();
                GameService.Result result = service.moveToAquarium(fish);
                statusLabel.setText(result.message());
                refresh();
            });

            Button sellButton = new Button("Sell");
            sellButton.getStyleClass().add(Theme.AQUA_BUTTON);
            sellButton.setMinWidth(Region.USE_COMPUTED_SIZE);
            sellButton.setPadding(new Insets(6, 20, 6, 18));
            sellButton.setOnAction(event -> {
                SoundEffects.playClick();
                GameService.Result result = service.sellFish(fish);
                statusLabel.setText(result.message());
                refresh();
            });

            HBox row = new HBox(12, itemLabel, spacer, addButton, sellButton);
            row.setAlignment(Pos.CENTER_LEFT);
            listContainer.getChildren().add(row);
        }

        for (Equipment equipment : ownedEquipment) {
            Label itemLabel = new Label(equipment.getName());
            itemLabel.getStyleClass().add(Theme.PAGE_TEXT);
            itemLabel.setPadding(new Insets(0, 10, 0, 2));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button installButton = new Button("Install");
            installButton.getStyleClass().add(Theme.AQUA_BUTTON);
            installButton.setMinWidth(Region.USE_COMPUTED_SIZE);
            installButton.setPadding(new Insets(6, 18, 6, 16));
            installButton.setOnAction(event -> {
                SoundEffects.playClick();
                GameService.Result result = service.placeEquipment(equipment);
                statusLabel.setText(result.message());
                refresh();
            });

            HBox row = new HBox(12, itemLabel, spacer, installButton);
            row.setAlignment(Pos.CENTER_LEFT);
            listContainer.getChildren().add(row);
        }
    }
}