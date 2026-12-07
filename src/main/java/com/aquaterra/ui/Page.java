package com.aquaterra.ui;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

/** Base screen layout for pages in the Aquaterra application. */
public abstract class Page extends BorderPane {
    /**
     * Reports whether this screen uses large navigation buttons.
     *
     * @return false by default
     */
    public boolean usesLargeNav() {
        return false;
    }

    /**
     * Reports whether this screen shows the coin counter in the top-right corner.
     *
     * @return false by default
     */
    public boolean showsTopCoinCounter() {
        return false;
    }

    /**
     * Updates displayed counters when shared game state changes.
     */
    public void refreshCounters() {
    }

    /**
     * Places the navigation bar at the bottom of this page.
     *
     * @param navBar navigation bar node
     */
    public void setNavBar(Region navBar) {
        setBottom(navBar);
    }

    /**
     * Runs refresh logic whenever this page becomes visible.
     */
    public void onShow() {
    }
}