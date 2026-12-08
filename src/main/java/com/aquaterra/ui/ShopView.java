package com.aquaterra.ui;

import java.util.List;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.model.Equipment;
import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishFood;
import com.aquaterra.model.Product;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
    private final Label restockLabel = uiFactory.label("");
    private final Label messageLabel = uiFactory.label("");
    private List<Product> lastShown = List.of();
    private final Timeline ticker;

    /**
     * Creates the shop screen for the supplied game service.
     *
     * @param service service used to access and update the game
     */
    public ShopView(GameService service) {
        this.service = service;
        this.state = service.getState();

        Label title = new Label("Shop");
        title.getStyleClass().add(Theme.PAGE_TITLE);
        title.setPadding(new Insets(2, 12, 2, 2));

        restockLabel.setPadding(new Insets(2, 10, 2, 4));
        messageLabel.setPadding(new Insets(0, 10, 0, 2));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(16, title, spacer, restockLabel);
        header.setAlignment(Pos.CENTER_LEFT);

        list.setPadding(new Insets(6));

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(245);
        scroll.setMaxHeight(260);
        scroll.getStyleClass().add("scroll-pane");

        VBox panel = new VBox(10, header, scroll, messageLabel);
        panel.getStyleClass().add(Theme.GLASS_PANEL);
        panel.setPadding(new Insets(18, 24, 16, 24));
        panel.setMaxSize(760, 400);
        BorderPane.setAlignment(panel, Pos.CENTER);
        BorderPane.setMargin(panel, new Insets(0, 20, 26, 20));
        setCenter(panel);

        ticker = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();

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

    /** Stops background updates when leaving the shop. */
    public void dispose() {
        ticker.stop();
    }

    private void tick() {
        if (getScene() == null) {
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
        int seconds = state.getStore().getSecondsUntilRestock();
        restockLabel.setText(String.format("Restocks in %d:%02d", seconds / 60, seconds % 60));
    }

    private void refresh() {
        lastShown = List.copyOf(state.getStore().getAvailableProducts());
        updateHeader();
        list.getChildren().clear();

        for (Product product : lastShown) {
            Label nameLabel = uiFactory.label(describe(product));
            nameLabel.setMinWidth(260);
            nameLabel.setPadding(new Insets(0, 10, 0, 2));

            HBox priceBox = new HBox(4,
                    uiFactory.iconView("/ui/coin.png", 18),
                    uiFactory.label(String.valueOf((int) product.getPrice())));
            priceBox.setAlignment(Pos.CENTER_LEFT);
            priceBox.setMinWidth(115);
            priceBox.setPadding(new Insets(0, 10, 0, 2));

            Region rowSpacer = new Region();
            HBox.setHgrow(rowSpacer, Priority.ALWAYS);

            Button buyButton = uiFactory.button("Buy", () -> {
                SoundEffects.playClick();
                messageLabel.setText(service.buy(product).message());
                refresh();
            });
            buyButton.setPadding(new Insets(6, 18, 6, 16));

            HBox row = new HBox(12, nameLabel, priceBox, rowSpacer, buyButton);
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