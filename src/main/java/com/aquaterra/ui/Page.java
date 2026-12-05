package com.aquaterra.ui;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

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