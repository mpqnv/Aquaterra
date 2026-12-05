package com.aquaterra.ui;

import com.aquaterra.GameService;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.net.URL;

/** Owns the root pane and swaps pages in and out, adding the shared nav bar. */
public class SceneNavigator {
    private final GameService service;
    private final StackPane root = new StackPane();
    private final MusicPlayer musicPlayer = new MusicPlayer(this::showHome);
    private Page current;

    public SceneNavigator(GameService service) {
        this.service = service;

        Image background = loadImage(Theme.BACKGROUND);
        if (background != null) {
            ImageView view = new ImageView(background);
            view.setPreserveRatio(false);
            view.fitWidthProperty().bind(root.widthProperty());
            view.fitHeightProperty().bind(root.heightProperty());
            root.getChildren().add(view);
        }
    }

    public StackPane getRoot() {
        return root;
    }

    public void showHome() {
        show(new HomeView(service));
    }

    public void showAquarium() {
        show(new AquariumView(service));
    }

    public void showInventory() {
        show(new InventoryView(service));
    }

    public void showShop() {
        show(new ShopView(service));
    }

    public void showMusicPlayer() {
        show(new MusicPlayerView(musicPlayer));
    }

    public void dispose() {
        disposeCurrent();
        musicPlayer.dispose();
    }

    private void show(Page page) {
        disposeCurrent();
        current = page;
        double size = page.usesLargeNav() ? Theme.NAV_BUTTON_SIZE : Theme.NAV_BUTTON_SIZE_COMPACT;
        HBox bar = new HBox(18,
                uiFactory.button("Home", this::showHome),
                iconButton("/ui/aquariumbutton.png", size, this::showAquarium),
                iconButton("/ui/inventorybutton.png", size, this::showInventory),
                iconButton("/ui/shoppingcart.png", size, this::showShop),
                iconButton("/ui/musicplayer.png", size, this::showMusicPlayer));
        bar.setAlignment(Pos.CENTER);
        page.setNavBar(bar);

        if (root.getChildren().size() > 1) {
            root.getChildren().remove(1, root.getChildren().size());
        }
        root.getChildren().add(page);
        page.onShow();
    }

    private void disposeCurrent() {
        if (current instanceof AquariumView view) {
            view.dispose();
        }
        current = null;
    }

    private Button iconButton(String path, double size, Runnable action) {
        Button button = new Button();
        Image image = loadImage(path);
        if (image != null) {
            ImageView icon = new ImageView(image);
            icon.setFitWidth(size);
            icon.setFitHeight(size);
            icon.setPreserveRatio(true);
            button.setGraphic(icon);
        }
        button.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        button.setOnAction(event -> action.run());
        return button;
    }

    private Image loadImage(String path) {
        URL resource = getClass().getResource(path);
        return resource == null ? null : new Image(resource.toExternalForm());
    }
}
