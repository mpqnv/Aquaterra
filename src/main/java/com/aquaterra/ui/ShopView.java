package com.aquaterra.ui;

import java.util.List;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.model.Equipment;
import com.aquaterra.model.Fish;
import com.aquaterra.model.FishFood;
import com.aquaterra.model.Product;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Screen view that displays available store items and lets the player buy them.
 *
 * Extends Page.java and places a scrollable store panel with header stats and status messages in the center region while inheriting bottom navigation support. Uses uiFactory, Theme styles, and Product subtypes (Fish, Equipment, FishFood) to render rows and Buy buttons.
 *
 * Reads coins, restock countdown, and available products from GameState, calls GameService to purchase items, and uses a one-second Timeline and onShow() to update timers and refresh when stock changes.
 */
public class ShopView extends Page {
    private final GameService service;
    private final GameState state;
    private final VBox list = new VBox(10);
    private final Label coinsLabel = uiFactory.label("");
    private final Label restockLabel = uiFactory.label("");
    private final Label messageLabel = uiFactory.label("");
    private List<Product> lastShown = List.of();
    private final Timeline ticker;

    public ShopView(GameService service) {
        this.service = service;
        this.state = service.getState();

        Label title = new Label("Shop");
        title.getStyleClass().add(Theme.PAGE_TITLE);

        // RESTOCK BUTTON +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
        // HBox header = new HBox(16, title, coinsLabel, uiFactory.button("Restock", ()
        // -> {
        // messageLabel.setText(service.resetStore().message());
        // refresh();
        // }));
        // header.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(16, title, coinsLabel, restockLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox panel = new VBox(12, header, scroll, messageLabel);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setMaxSize(760, 560);
        setCenter(panel);

        ticker = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();

        refresh();
    }

    @Override
    public void onShow() {
        refresh();
    }

    private void tick() {
        if (getScene() == null) { // the page was replaced by another one, so stop ticking
            ticker.stop();
            return;
        }
        if (!state.getStore().getAvailableProducts().equals(lastShown)) {
            messageLabel.setText("The shop restocked!");
            refresh();
        } else {
            updateHeader();
        }
    }

    private void updateHeader() {
        coinsLabel.setText(String.format("Coins: %.0f", state.getInventory().getMoney()));
        int seconds = state.getStore().getSecondsUntilRestock();

        restockLabel.setText(String.format("Restocks in %d:%02d", seconds / 60, seconds % 60));
    }

    private void refresh() {
        lastShown = List.copyOf(state.getStore().getAvailableProducts());
        updateHeader();
        list.getChildren().clear();

        for (Product product : lastShown) {
            HBox row = new HBox(10,
                    uiFactory.label(describe(product) + " - " + (int) product.getPrice() + " coins"),
                    uiFactory.button("Buy", () -> {
                        messageLabel.setText(service.buy(product).message());
                        refresh();
                    }));
            row.setAlignment(Pos.CENTER_LEFT);
            list.getChildren().add(row);
        }
    }

    private String describe(Product product) {
        if (product instanceof Fish fish) {
            return fish.getName();
        }
        if (product instanceof Equipment equipment) {
            return equipment.getName();
        }
        if (product instanceof FishFood food) {
            return "Fish food x" + food.getQuantity();
        }
        return product.getId();
    }
}
