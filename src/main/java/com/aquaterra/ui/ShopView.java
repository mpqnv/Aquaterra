package com.aquaterra.ui;

import com.aquaterra.GameService;
import com.aquaterra.GameState;
import com.aquaterra.equipment.Equipment;
import com.aquaterra.fish.Fish;
import com.aquaterra.food.FishFood;
import com.aquaterra.product.Product;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Shows the store's current stock and lets the player buy items. */
public class ShopView extends Page {
    private final GameService service;
    private final GameState state;
    private final VBox list = new VBox(10);
    private final Label coinsLabel = uiFactory.label("");
    private final Label messageLabel = uiFactory.label("");

    public ShopView(GameService service) {
        this.service = service;
        this.state = service.getState();

        Label title = new Label("Shop");
        title.getStyleClass().add(Theme.PAGE_TITLE);

        HBox header = new HBox(16, title, coinsLabel, uiFactory.button("Restock", () -> {
            messageLabel.setText(service.resetStore().message());
            refresh();
        }));
        header.setAlignment(Pos.CENTER_LEFT);

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox panel = new VBox(12, header, scroll, messageLabel);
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
        coinsLabel.setText(String.format("Coins: %.0f", state.getInventory().getMoney()));
        list.getChildren().clear();

        for (Product product : state.getStore().getAvailableProducts()) {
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
