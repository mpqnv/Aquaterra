package com.aquaterra;

import com.aquaterra.model.Equipment;
import com.aquaterra.fish.Fish;
import com.aquaterra.model.Inventory;
import com.aquaterra.model.Product;

/**
 * Single entry point for every player action. UI code calls these methods
 * and shows the returned message; it never touches the model rules directly.
 */
public class GameService {
    public static final double FEED_AMOUNT = 20;
    public static final double SELL_RATIO = 0.5;
    public static final double COINS_PER_FEED = 3;
    public static final double HEALTH_PER_FEED = 5;

    /** Represents the outcome of a player action and a message for the UI. */
    public record Result(boolean success, String message) {
        static Result ok(String message) {
            return new Result(true, message);
        }

        static Result fail(String message) {
            return new Result(false, message);
        }
    }

    private final GameState state;

    /**
     * Creates a service for player actions using the specified game state.
     *
     * @param state shared game state to update
     */
    public GameService(GameState state) {
        this.state = state;
    }

    public GameState getState() {
        return state;
    }

    /**
     * Attempts to purchase a product currently offered by the store.
     *
     * @param product product to purchase
     * @return the outcome and user-facing message
     */
    public Result buy(Product product) {
        if (product == null) {
            return Result.fail("Nothing selected.");
        }
        Inventory inventory = state.getInventory();
        if (inventory.getMoney() < product.getPrice()) {
            return Result.fail("Not enough coins.");
        }
        if (state.getStore().buyProduct(inventory, product) == null) {
            return Result.fail("This item is no longer available.");
        }
        return Result.ok("Purchased for " + product.getPrice() + " coins.");
    }

    /**
     * Attempts to move an owned fish into the aquarium.
     *
     * @param fish fish to move
     * @return the outcome and user-facing message
     */
    public Result moveToAquarium(Fish fish) {
        if (fish == null || !state.getInventory().getOwnedFish().contains(fish)) {
            return Result.fail("You don't own this fish.");
        }
        if (fish.getInAquarium()) {
            return Result.fail("Fish is already in the aquarium.");
        }
        if (!state.getAquarium().addFish(fish)) {
            return Result.fail("The aquarium is full.");
        }
        return Result.ok(fish.getName() + " added to the aquarium.");
    }

    /**
     * Attempts to install owned equipment in the aquarium.
     *
     * @param equipment equipment to install
     * @return the outcome and user-facing message
     */
    public Result placeEquipment(Equipment equipment) {
        if (equipment == null || !state.getInventory().getOwnedEquipment().contains(equipment)) {
            return Result.fail("You don't own this equipment.");
        }
        if (equipment.getEquipmentType() == null) {
            return Result.fail("This equipment can't be installed.");
        }
        if (state.getAquarium().checkForEquipment(equipment.getEquipmentType())) {
            return Result.fail(equipment.getName() + " is already installed.");
        }
        state.getAquarium().addEquipment(equipment.getEquipmentType());
        state.getInventory().removeEquipment(equipment);
        return Result.ok(equipment.getName() + " installed.");
    }

    /**
     * Attempts to feed an aquarium fish using one unit of fish food.
     *
     * @param fish fish to feed
     * @return the outcome and user-facing message
     */
    public Result feed(Fish fish) {
        if (fish == null || !fish.getInAquarium()) {
            return Result.fail("Fish must be in the aquarium.");
        }
        if (fish.getHealth() <= 0) {
            return Result.fail("Fish is dead.");
        }
        if (fish.getHunger() >= 100) {
            return Result.fail(fish.getName() + " is not hungry.");
        }
        if (!state.getInventory().useFishFood()) {
            return Result.fail("No fish food left.");
        }
        double before = fish.getHunger();
        fish.setHunger(before + FEED_AMOUNT);
        double restored = fish.getHunger() - before;

        double reward = (COINS_PER_FEED + state.getEquipmentBonus(fish)) * restored / FEED_AMOUNT;
        Inventory inventory = state.getInventory();
        inventory.setMoney(inventory.getMoney() + reward);

        // fish with their required equipment installed recover a little health per food
        if (state.hasRequiredEquipment(fish)) {
            fish.setHealth(fish.getHealth() + HEALTH_PER_FEED);
        }

        return Result.ok(String.format("Fed %s. +%.1f coins.", fish.getName(), reward));
    }

    /**
     * Sells an owned fish and credits its resale value to the player's balance.
     *
     * @param fish fish to sell
     * @return the outcome and user-facing message
     */
    public Result sellFish(Fish fish) {
        Inventory inventory = state.getInventory();
        if (fish == null || !inventory.getOwnedFish().contains(fish)) {
            return Result.fail("You don't own this fish.");
        }
        double value = fish.getPrice() * SELL_RATIO;
        state.getAquarium().removeFish(fish);
        inventory.removeFish(fish);
        inventory.setMoney(inventory.getMoney() + value);
        return Result.ok("Sold " + fish.getName() + " for " + value + " coins.");
    }

    /**
     * Restocks the store using the current inventory.
     *
     * @return the outcome and user-facing message
     */
    public Result resetStore() {
        state.getStore().resetStore(state.getInventory());
        return Result.ok("Store restocked.");
    }
}
