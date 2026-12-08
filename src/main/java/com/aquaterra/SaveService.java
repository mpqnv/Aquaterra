package com.aquaterra;

import com.aquaterra.model.Equipment;
import com.aquaterra.model.EquipmentTypes;
import com.aquaterra.fish.Fish;
import com.aquaterra.model.Inventory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.EnumSet;
import java.util.List;

/** Saves and loads game state to and from a JSON file. */
public class SaveService {
    /**
     * create an ObjectMapper
     * INDENT_OUTPUT makes the JSON easier to read by indenting lines
     * FAIL_ON_MISSING_CREATOR_PROPERTIES prevents Jackson from accepting save data that's missing req record props
     * FAIL_ON_NULL_CREATOR_PROPERTIES same thing but prevents int, double, and boolean from silently accepting null
     * FAIL_ON_TRAILING_TOKENS rejects unexpected extra content after the main JSON value
     */
    private final ObjectMapper mapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    // save file location
    private final Path savePath;

    /**
     * Creates a save service for the specified save file.
     *
     * @param savePath path to the save file
     */
    public SaveService(Path savePath) {
        this.savePath = savePath.toAbsolutePath();
    }

    /**
     * Writes the current game state to the configured save file.
     *
     * @param state game state to serialize
     * @throws IOException if the save cannot be written
     */
    public void save(GameState state) throws IOException {
        // get existing player inventory from GameState
        Inventory inventory = state.getInventory();

        /**
         * convert every Fish object to a FishData record
         * .stream() creates a stream from the collection so we can process it
         */
        List<SaveData.FishData> fish = inventory.getOwnedFish()
            .stream()
            .map(f -> new SaveData.FishData(
                    f.getId(),
                    f.getSpecies(),
                    f.getName(),
                    f.getHealth(),
                    f.getHunger(),
                    f.getInAquarium()
            ))
            .toList();

        // same thing but it converts Equipment objects into EquipmentData records
        List<SaveData.EquipmentData> equipment = inventory.getOwnedEquipment().stream().map(e -> new SaveData.EquipmentData(e.getId(), e.getEquipmentType())).toList();
        
        // make a SaveData object containing all the things we want to save
        SaveData data = new SaveData(
            inventory.getMoney(),
            inventory.getFishFood(),
            fish,
            equipment,
            state.getAquarium().getInstalledEquipment()
        );

        /**
         * savePath.getParent() retrieves the directory containing the save file
         * Files.createDirectories() creates that directory if it doesn't exist
         */
        Files.createDirectories(savePath.getParent());

        // creates a temp file in the same directory as the actual save file
        Path temp = Files.createTempFile(
            savePath.getParent(), "aquaterra-" , ".tmp"
        );
        
        /**
         * performs serialization
         * mapper.writeValue() accepts 2 values
         * temp.toFile() is the destination file
         * data is the java object that's being converted to JSON
         */
        try {
            mapper.writeValue(temp.toFile(), data);

            try {
                /**
                 * Files.move() moves the temp file to the actual save location
                 * REPLACE_EXISTING lets it overwrite an existing save wherever is supported by the move op
                 * ATOMIC_MOVE requests that the file movement occur as a single atomic filesystem op
                 */
                Files.move(temp, savePath,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, savePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /**
     * Loads and validates game state from the configured save file.
     *
     * @return the restored game state
     * @throws IOException if the file cannot be read or contains invalid data
     */
    public GameState load() throws IOException {
        /**
         * mapper.readValue deserializes
         * savePath.toFile is the JSON file being read
         * SaveData.class is the type of Java object Jackson should make
         */
        SaveData data = mapper.readValue(
            savePath.toFile(), SaveData.class
        );

        /**
         * call restore method to reconstruct the game
         * if it produces either IllegalArgumentException or NullPointerException, it gets converted into an IOException
         */
        try {
            return restore(data);
        }
        catch (IllegalArgumentException | NullPointerException e) {
            throw new IOException("Invalid save data.", e);
        }
    }

    private GameState restore(SaveData data) {
        /**
         * validate saved inventory
         * Double.isFinite() checks that the money value isn't positive or negative infinity or NaN
         * also checks negative money or fish food
         */
        if (!Double.isFinite(data.money()) || data.money() < 0 || data.fishFood() < 0) {
            throw new IllegalArgumentException("Invalid inventory values.");
        }
        
        /**
         * create inventory with saved amount of fish food
         * then restore saved money using setMoney()
         */
        Inventory inventory = new Inventory(0, data.fishFood());
        inventory.setMoney(data.money());
        
        // uses the overloaded constructor in GameState.java
        GameState state = new GameState(inventory);

        // loop through saved fish
        for (SaveData.FishData savedFish : data.fish()) {
            // validate health and hunger
            if (!Double.isFinite(savedFish.health())
                || savedFish.health() <= 0
                || savedFish.health() > 100
                || !Double.isFinite(savedFish.hunger())
                || savedFish.hunger() < 0
                || savedFish.hunger() > 100
            ) {
                throw new IllegalArgumentException("Invalid fish health or hunger");
            }

            // create an actual Fish object using the OG ID and species
            Fish fish = new Fish(savedFish.id(), savedFish.species());

            // the other properties of the fish
            fish.setName(savedFish.name());
            fish.setHealth(savedFish.health());
            fish.setHunger(savedFish.hunger());

            // add the fish back to the inventory
            if (!inventory.addProduct(fish)) {
                throw new IllegalArgumentException("Duplicate fish.");
            }

            // restore aquarium membership
            // checks whether the fish was inside the aquarium when game was saved
            if (savedFish.inAquarium()) {
                if (!state.getAquarium().addFish(fish)) {
                    throw new IllegalArgumentException("Unable to restore aquarium fish.");
                }
            }
        }

        /**
         * create an EnumSet
         * noneOf() makes an initially empty set
         * using this to track which equipment slots have already been restored
         */
        var ownedSlots = EnumSet.noneOf(EquipmentTypes.Slot.class);

        // iterate through all saved equipment records and reconstruct actual Equipment objects
        for (SaveData.EquipmentData savedEquipment : data.ownedEquipment()) {
            Equipment equipment = new Equipment(savedEquipment.id(), savedEquipment.equipmentType());

            // ownedSlots.add() returns false if the slot already exists in the set
            if (!ownedSlots.add(equipment.getSlot()) || !inventory.addProduct(equipment)) {
                throw new IllegalArgumentException("Invalid owned equipment.");
            }
        }

        /**
         * restores equipment that was already installed in the aquarium
         */
        var installedSlots = EnumSet.noneOf(EquipmentTypes.Slot.class);

        for (EquipmentTypes equipment : data.installedEquipment()) {
            if (!installedSlots.add(equipment.getSlot())) {
                throw new IllegalArgumentException("Duplicate installed equipment slot.");
            }

            state.getAquarium().addEquipment(equipment);
        }

        /**
         * restore the store
         * restocks it based on the reconstructed inventory
         */
        state.getStore().resetStore(inventory);

        // return the fully constructed GameState
        return state;
    }

    /**
     * Loads the saved game, or creates a new game if no save file exists.
     *
     * @return the loaded or newly initialized game state
     * @throws IOException if an existing save cannot be read
     */
    public GameState loadOrNew() throws IOException {
        if (Files.notExists(savePath)) {
            return new GameState();
        }

        return load();
    }
}
