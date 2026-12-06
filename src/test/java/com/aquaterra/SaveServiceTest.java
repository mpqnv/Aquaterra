package com.aquaterra;

import com.aquaterra.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaveServiceTest {
    @TempDir
    Path tempDir;

    @Test 
    void savesAndLoadsInventory() throws IOException {
        GameState state = new GameState();

        state.getInventory().setMoney(250.5);
        state.getInventory().addFishFood(10);

        SaveService service = new SaveService(tempDir.resolve("save.json"));

        service.save(state);

        GameState loaded = service.load();

        assertEquals(250.5, loaded.getInventory().getMoney());
        assertEquals(15, loaded.getInventory().getFishFood());
    }
}
