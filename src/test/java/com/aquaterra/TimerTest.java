package com.aquaterra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishSpecies;
import org.junit.jupiter.api.Test;

class TimerTest {
    @Test
    void livingAquariumFishEarnHalfTheirPriceEveryThreeMinutes() {
        GameState state = new GameState();
        Fish fish = new Fish("income-fish", FishSpecies.SHARK);
        state.getInventory().addProduct(fish);
        assertTrue(state.getAquarium().addFish(fish));

        double startingMoney = state.getInventory().getMoney();
        Timer timer = new Timer(state);

        for (int second = 0; second < 179; second++) {
            timer.tick();
        }
        assertEquals(startingMoney, state.getInventory().getMoney());

        timer.tick();

        assertEquals(startingMoney + fish.getPrice() * 0.5, state.getInventory().getMoney());
    }
}
