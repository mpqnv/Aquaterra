package com.aquaterra;

import com.aquaterra.fish.Fish;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Advances aquarium fish hunger, health, and income over time, and removes fish that die.
 */
public class Timer {
    private static final int HUNGER_INTERVAL = 15;
    private static final int HUNGER_LOSS = 10;

    private static final int STARVATION_INTERVAL = 5;
    private static final int STARVATION_DAMAGE = 10;

    private static final int INCOME_INTERVAL = 60;
    private static final double INCOME_PRICE_MULTIPLIER = 0.5;

    private final GameState gameState;
    private final Timeline timeline;

    private final Map<Fish, FishTimer> fishTimers = new HashMap<>();

    /** Tracks elapsed hunger, starvation, and income time for one fish. */
    private final class FishTimer {
        int hungerSec;
        int starveSec;
        int incomeSec;
    }

    public Timer(GameState gameState) {
        this.gameState = gameState;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void start() {
        timeline.play();
    }

    public void stop() {
        timeline.stop();
    }

    void tick() {
        List<Fish> fishList = gameState.getAquarium().getFish();

        fishTimers.keySet().retainAll(fishList);

        for (Fish fish : fishList) {
            FishTimer timer = fishTimers.computeIfAbsent(fish, key -> new FishTimer());

            if (fish.getHealth() > 0) {
                updateStarvation(fish, timer);
                updateHunger(fish, timer);
                if (fish.getHealth() > 0) {
                    updateIncome(fish, timer);
                }
            }

            if (fish.getHealth() <= 0) {
                gameState.removeDeadFish(fish);
                fishTimers.remove(fish);
            }
        }
    }

    private void updateHunger(Fish fish, FishTimer timer) {
        timer.hungerSec++;

        if (timer.hungerSec >= HUNGER_INTERVAL) {
            fish.setHunger(fish.getHunger() - HUNGER_LOSS);

            timer.hungerSec = 0;
        }
    }

    private void updateIncome(Fish fish, FishTimer timer) {
        timer.incomeSec++;

        if (timer.incomeSec >= INCOME_INTERVAL) {
            // generates money proportionate to purchase price
            gameState.getInventory().addMoney(fish.getPrice() * INCOME_PRICE_MULTIPLIER);
            timer.incomeSec -= INCOME_INTERVAL;
        }
    }

    private void updateStarvation(Fish fish, FishTimer timer) {
        if (fish.getHunger() == 0) {
            timer.starveSec++;

            if (timer.starveSec >= STARVATION_INTERVAL) {
                fish.setHealth(fish.getHealth() - STARVATION_DAMAGE);

                timer.starveSec = 0;
            }
        } else {
            timer.starveSec = 0;
        }
    }
}