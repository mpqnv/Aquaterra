package com.aquaterra.ui;

import com.aquaterra.GameService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;

/** Coordinates navigation between application screens and shared top-level UI. */
public class SceneNavigator {
    private static final double TOP_ICON_SIZE = 44;
    private static final double TOP_VALUE_WIDTH = 80;

    private final GameService service;
    private final StackPane root = new StackPane();
    private final MusicPlayer musicPlayer = new MusicPlayer(this::showHome);
    private final Label topCoinsValue;
    private final Label topFishValue;
    private final Label topFoodValue;
    private final VBox topCountersBox;
    private final Timeline counterPoller;
    private Page current;

    /**
     * Creates a navigator that displays screens backed by the supplied service.
     *
     * @param service service used by application screens
     */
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

        topCoinsValue = createTopValueLabel();
        topFishValue = createTopValueLabel();
        topFoodValue = createTopValueLabel();

        HBox coinRow = counterRow("/ui/coin.png", topCoinsValue);
        HBox fishRow = counterRow("/ui/aquaterralogo.png", topFishValue);
        HBox foodRow = counterRow("/ui/fishfood.png", topFoodValue);

        topCountersBox = new VBox(6, coinRow, fishRow, foodRow);
        topCountersBox.setAlignment(Pos.CENTER_RIGHT);
        topCountersBox.setPadding(new Insets(12, 18, 4, 14));
        topCountersBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        counterPoller = new Timeline(new KeyFrame(Duration.millis(500), event -> refreshTopCounters()));
        counterPoller.setCycleCount(Timeline.INDEFINITE);
        counterPoller.play();

        SoundEffects.playBootup();
        SoundEffects.startAmbient();
    }

    /**
     * Returns the root node containing the current screen.
     *
     * @return application root pane
     */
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

    /** Stops navigation-related timelines and releases shared media resources. */
    public void dispose() {
        counterPoller.stop();
        disposeCurrent();
        musicPlayer.dispose();
        SoundEffects.stopAmbient();
    }

    private Label createTopValueLabel() {
        Label label = new Label();
        label.getStyleClass().add(Theme.PAGE_TITLE);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.setPadding(new Insets(2, 8, 2, 4));
        label.setMinWidth(TOP_VALUE_WIDTH);
        label.setPrefWidth(TOP_VALUE_WIDTH);
        return label;
    }

    private HBox counterRow(String iconPath, Label valueLabel) {
        StackPane iconSlot = new StackPane(uiFactory.iconView(iconPath, TOP_ICON_SIZE));
        iconSlot.setMinSize(TOP_ICON_SIZE, TOP_ICON_SIZE);
        iconSlot.setPrefSize(TOP_ICON_SIZE, TOP_ICON_SIZE);
        iconSlot.setMaxSize(TOP_ICON_SIZE, TOP_ICON_SIZE);
        iconSlot.setAlignment(Pos.CENTER);

        HBox row = new HBox(12, iconSlot, valueLabel);
        row.setAlignment(Pos.CENTER_RIGHT);
        return row;
    }

    private void show(Page page) {
        disposeCurrent();
        current = page;
        double size = page.usesLargeNav() ? Theme.NAV_BUTTON_SIZE : Theme.NAV_BUTTON_SIZE_COMPACT;
        HBox bar = new HBox(18,
                uiFactory.imageButton("/ui/aquariumbutton.png", size, size, this::showAquarium),
                uiFactory.imageButton("/ui/inventorybutton.png", size, size, this::showInventory),
                uiFactory.imageButton("/ui/shoppingcart.png", size, size, this::showShop),
                uiFactory.imageButton("/ui/musicplayer.png", size, size, this::showMusicPlayer));
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(0, 0, 16, 0));
        BorderPane.setAlignment(bar, Pos.BOTTOM_CENTER);
        page.setNavBar(bar);

        if (root.getChildren().size() > 1) {
            root.getChildren().remove(1, root.getChildren().size());
        }
        root.getChildren().add(page);

        if (page.showsTopCoinCounter()) {
            refreshTopCounters();
            BorderPane.setAlignment(topCountersBox, Pos.TOP_RIGHT);
            BorderPane.setMargin(topCountersBox, new Insets(18, 16, 0, 0));
            page.setTop(topCountersBox);
        }

        page.onShow();
    }

    private void refreshTopCounters() {
        topCoinsValue.setText(String.format("%.0f", service.getState().getInventory().getMoney()));
        topFishValue.setText(String.valueOf(service.getState().getAquarium().getFish().size()));
        topFoodValue.setText(String.valueOf(service.getState().getInventory().getFishFood()));
        if (current != null) {
            current.refreshCounters();
        }
    }

    private void disposeCurrent() {
        if (current instanceof AquariumView view) {
            view.dispose();
        } else if (current instanceof ShopView view) {
            view.dispose();
        }
        current = null;
    }

    private Image loadImage(String path) {
        URL resource = getClass().getResource(path);
        return resource == null ? null : new Image(resource.toExternalForm());
    }
}