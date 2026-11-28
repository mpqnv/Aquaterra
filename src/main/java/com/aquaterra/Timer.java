package com.aquaterra;

import com.aquaterra.model.Fish;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Timer {
    private static final int HUNGER_INTERVAL = 15;
    private static final int HUNGER_LOSS = 10;

    private static final int STARVATION_INTERVAL = 5;
    private static final int STARVATION_DAMAGE = 10;

    private static final int EQUIPMENT_INTERVAL = 10;
    private static final int EQUIPMENT_DAMAGE = 5; 

    private final GameState gameState;
    private final Timeline timeline;

    private final Map<Fish, FishTimer> fishTimers = new HashMap<>();

    private final class FishTimer {
        int hungerSec;
        int starveSec;
        int equipSec;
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
                updateEquipment(fish, timer);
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

    private void updateStarvation(Fish fish, FishTimer timer) {
        if (fish.getHunger() == 0) {
            timer.starveSec++;

            if (timer.starveSec >= STARVATION_INTERVAL) {
                fish.setHealth(fish.getHealth() - STARVATION_DAMAGE);

                timer.starveSec = 0;
            }
        }
        else {
            timer.starveSec = 0;
        }
    }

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
        }
        else { 
            timer.equipSec = 0;
        }
    }
}
