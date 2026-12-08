package com.aquaterra;

import com.aquaterra.fish.Fish;
import com.aquaterra.model.Inventory;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Runs recurring fish care, equipment, and income updates. */
public class Timer {
    private static final int HUNGER_INTERVAL = 5;
    private static final int HUNGER_LOSS = 10;

    private static final int STARVATION_INTERVAL = 5;
    private static final int STARVATION_DAMAGE = 10;

    // a fish missing the equipment its species needs to lose health over time
    private static final int EQUIPMENT_INTERVAL = 10;
    private static final int EQUIPMENT_DAMAGE = 2;

    private static final int INCOME_INTERVAL = 60;
    private static final double INCOME_PER_FISH = 2;

    private final GameState gameState;
    private final Timeline timeline;

    private final Map<Fish, FishTimer> fishTimers = new HashMap<>();
    private int incomeSec; // The fish have one shared counter, not seperate per fish

    /** Tracks elapsed interval counters for an individual fish. */
    private final class FishTimer {
        int hungerSec;
        int starveSec;
        int equipSec;
    }

    /**
     * Creates the recurring game timer for the given game state.
     *
     * @param gameState game state updated by timer ticks
     */
    public Timer(GameState gameState) {
        this.gameState = gameState;

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    /** Starts recurring game updates. */
    public void start() {
        timeline.play();
    }

    /** Stops recurring game updates. */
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
                updateEquipment(fish, timer);
            }

            if (fish.getHealth() <= 0) {
                gameState.removeDeadFish(fish);
                fishTimers.remove(fish);
            }
        }
        updateIncome();
        gameState.getStore().tick(gameState.getInventory());
    }

    private void updateIncome() {
        incomeSec++;
        if (incomeSec < INCOME_INTERVAL) {
            return;
        }
        incomeSec = 0;

        double income = 0;
        for (Fish fish : gameState.getAquarium().getFish()) {
            income += INCOME_PER_FISH + gameState.getEquipmentBonus(fish);
        }
        if (income > 0) {
            Inventory inventory = gameState.getInventory();
            inventory.setMoney(inventory.getMoney() + income);
        }
    }

    private void updateHunger(Fish fish, FishTimer timer) {
        timer.hungerSec++;

        if (timer.hungerSec >= HUNGER_INTERVAL) {
            fish.setHunger(fish.getHunger() - HUNGER_LOSS);

            timer.hungerSec = 0;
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

    // checkForEquipment accepts the required tier or better, so upgrades still
    // count
    private void updateEquipment(Fish fish, FishTimer timer) {
        boolean missingEquip = fish.getSpecies()
                .getReqEquipment()
                .map(equipment -> !gameState.getAquarium().checkForEquipment(equipment))
                .orElse(false);

        if (missingEquip) {
            timer.equipSec++;

            if (timer.equipSec >= EQUIPMENT_INTERVAL) {
                fish.setHealth(fish.getHealth() - EQUIPMENT_DAMAGE);
                timer.equipSec = 0;
            }
        } else {
            timer.equipSec = 0;
        }
    }
}