package com.aquaterra;

import static org.junit.jupiter.api.Assertions.*;

import com.aquaterra.equipment.Equipment;
import com.aquaterra.equipment.EquipmentFactory;
import com.aquaterra.equipment.EquipmentTypes;
import com.aquaterra.fish.Fish;
import com.aquaterra.fish.FishSpecies;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameServiceTest {
    private GameState state;
    private GameService service;

    @BeforeEach
    void setUp() {
        state = new GameState();
        service = new GameService(state);
        state.getInventory().setMoney(1000);
    }

    private Fish storeFish() {
        return (Fish) state.getStore().getAvailableProducts().stream()
                .filter(p -> p instanceof Fish).findFirst().orElseThrow();
    }

    @Test
    void buyMovesFishFromStoreToInventoryAndChargesMoney() {
        Fish fish = storeFish();
        assertTrue(service.buy(fish).success());
        assertTrue(state.getInventory().getOwnedFish().contains(fish));
        assertFalse(state.getStore().getAvailableProducts().contains(fish));
        assertEquals(1000 - fish.getPrice(), state.getInventory().getMoney());
    }

    @Test
    void buyFailsWithoutMoney() {
        state.getInventory().setMoney(0);
        assertFalse(service.buy(storeFish()).success());
    }

    @Test
    void moveToAquariumRequiresOwnership() {
        Fish fish = storeFish();
        assertFalse(service.moveToAquarium(fish).success());
        service.buy(fish);
        assertTrue(service.moveToAquarium(fish).success());
        assertTrue(fish.getInAquarium());
    }

    @Test
    void feedConsumesFoodAndRaisesHunger() {
        Fish fish = new Fish("f1", FishSpecies.GOLDFISH);
        state.getInventory().addProduct(fish);
        service.moveToAquarium(fish);
        fish.setHunger(10);
        int food = state.getInventory().getFishFood();
        assertTrue(service.feed(fish).success());
        assertEquals(30, fish.getHunger());
        assertEquals(food - 1, state.getInventory().getFishFood());
    }

    @Test
    void placeEquipmentInstallsAndConsumesItem() {
        Equipment filter = EquipmentFactory.createEquipment(EquipmentTypes.BASIC_FILTER);
        assertTrue(state.getInventory().addProduct(filter));
        assertTrue(service.placeEquipment(filter).success());
        assertTrue(state.getAquarium().checkForEquipment(EquipmentTypes.BASIC_FILTER));
        assertFalse(state.getInventory().getOwnedEquipment().contains(filter));
    }

    @Test
    void sellFishPaysHalfPriceAndRemovesFish() {
        Fish fish = new Fish("f2", FishSpecies.SHARK);
        state.getInventory().addProduct(fish);
        service.moveToAquarium(fish);
        assertTrue(service.sellFish(fish).success());
        assertEquals(1050, state.getInventory().getMoney());
        assertFalse(fish.getInAquarium());
        assertTrue(state.getAquarium().getFish().isEmpty());
    }

    @Test
    void resetStoreRestocksCatalog() {
        Fish fish = storeFish();
        service.resetStore();
        assertFalse(state.getStore().getAvailableProducts().contains(fish));
        assertFalse(state.getStore().getAvailableProducts().isEmpty());
    }
}
