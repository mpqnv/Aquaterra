# Aquaterra

A JavaFX aquarium game: buy fish and equipment, feed your fish, and grow your tank.

---

## Get Started

### Prerequisites
- **JDK 26** (the project compiles with `maven.compiler.release` 26)
- Git
- Maven is optional, since the included Maven Wrapper (`mvnw`) is used

### Clone
```bash
git clone https://github.com/mpqnv/Aquaterra.git
cd Aquaterra
```

### Run
```bash
./mvnw javafx:run
```
On Windows PowerShell, use `.\mvnw.cmd javafx:run`.

### Test
```bash
./mvnw test
```

### Open in IntelliJ IDEA
1. **File → Open** and select the project folder.
2. Set the project SDK to JDK 26 under **File → Project Structure**.
3. Let Maven import the dependencies, then run `com.aquaterra.Main`.

---

## Project Documentation (Outline)

### 1. Code Structure
- Packages: `com.aquaterra` (entry points and services), `ui`, `model`, `fish`, and `store`
- Dependencies point one way: `ui` calls `GameService`, which changes the `model`, `fish`, and `store` classes. The model never depends on the UI.

**`com.aquaterra` (entry points and services)**

| Class | Responsibility |
|-------|----------------|
| `Main` | JavaFX entry point: creates the game, starts the timer, shows the first page, and saves on exit |
| `GameService` | Single entry point for every player action (buy, sell, feed, install, move to tank, restock); returns a `Result` |
| `GameState` | Holds the shared `Inventory`, `Aquarium`, and `StoreService`; computes equipment checks and bonuses |
| `Timer` | Once-per-second game loop: store countdown, fish hunger, health, equipment damage, and passive income |
| `SaveService` | Saves and loads game state to and from a JSON file |
| `SaveData` | Serializable snapshot records (including fish and equipment data) used by `SaveService` |

**`model`**

| Class | Responsibility |
|-------|----------------|
| `Product` | Abstract base for anything with an id and a price |
| `Equipment` | A piece of equipment owned or installed by the player |
| `EquipmentTypes` | Enum of equipment types, their slots, tiers, and coin modifiers |
| `EquipmentFactory` | Creates equipment of a given or random type |
| `Inventory` | The player's money, fish food, owned fish, and owned equipment |
| `Aquarium` | The fish and installed equipment in the tank, with a capacity limit |

**`fish`**

| Class | Responsibility |
|-------|----------------|
| `Fish` | A fish with species, health, hunger, and tank status |
| `FishSpecies` | Enum of species with price, required equipment, and image |
| `FishFactory` | Creates random or specific fish |
| `FishFood` | A quantity of fish food as a product |
| `FishFoodFactory` | Creates fish food products with unique ids |

**`store`**

| Class | Responsibility |
|-------|----------------|
| `Store` | Holds the products for sale and rejects duplicate ids |
| `StoreCatalog` | Builds a store with the default fish and equipment |
| `StoreService` | Restock countdown, restocking, and purchases |

**`ui`**

| Class | Responsibility |
|-------|----------------|
| `Page` | Abstract base for every screen: nav bar placement and `onShow` / `refreshCounters` hooks |
| `SceneNavigator` | Shows one page at a time, builds the nav bar and top counters, and disposes old pages |
| `HomeView`, `ShopView`, `InventoryView`, `AquariumView`, `MusicPlayerView` | The screens; they display state and send clicks to `GameService` |
| `FishGridPane` | Draws the fish grid with live health and hunger bars |
| `MusicPlayer` | Background music player with clickable controls over the device artwork |
| `SoundEffects` | Click, feed, startup, and ambient sounds |
| `Theme` | Shared stylesheet path, style class names, and sizes |
| `uiFactory` | Static helpers that create styled buttons, labels, and icons |

### 2. Error Handling
- Predictable errors: `GameService.Result(success, message)` for player actions
- Exceptions for invalid construction (`IllegalArgumentException`)
- _TODO: document each failure case and its message_

### 3. API Contracts (Javadoc)
- Public methods of `GameService`, `Inventory`, `StoreService`, and `Aquarium`
- Preconditions, return values, and failure behavior
- _TODO: add missing Javadoc, then generate it with `./mvnw javadoc:javadoc`_

### 4. UML Diagrams
- Class diagram (model and service layers)
- Sequence diagram (e.g. buying an item from the shop)
- _TODO: add diagrams and check them against the code_

### 5. Build and Run
- See [Get Started](#get-started)

### 6. Sample Data
- Starting state: 100 coins, 5 fish food, an empty aquarium
- Store catalog: 3 random fish, one equipment item per slot, and fish food
- _TODO: add example fish and equipment values_

### 7. Requirements-to-Test Map

| Requirement | Test |
|-------------|------|
| _TODO: e.g. Player can buy a product_ | _TODO: e.g. `GameServiceTest`_ |

### 8. Design Rationale
- Why `GameService` is the single entry point for the UI
- Why factories create products
- See [Patterns in Codespace](#patterns-in-codespace)
- _TODO: add trade-offs and alternatives considered_


---

## Equipment Coin Modifiers

Each fish species requires one piece of equipment to stay healthy. A fish without it loses health over time. A fish with it installed earns a **coin bonus** proportional to its own coin value.

### Required equipment per species

| Species | Coin value | Required equipment |
|---------|-----------:|--------------------|
| Betta Fish | 7 | Water Heater |
| Goldfish | 10 | Basic Filter |
| Clownfish | 25 | Water Conditioner |
| Yellow Tang | 30 | LED Light |
| Sea Horse | 60 | Auto Feeder |
| Octopus | 100 | Thermometer |
| Shark | 1000 | Ultra Filter |

A higher tier of the same slot also satisfies the requirement. For example, an Ultra Filter covers a Goldfish.

### Modifier formula

```
bonus = fish coin value × (2% × tier of the installed equipment)
```

| Installed tier | Modifier |
|---------------:|---------:|
| 1 | 2% |
| 2 | 4% |
| 3 | 6% |

Only **installed** equipment counts. Equipment that is still in your inventory has no effect.

### Health and equipment
- **Missing equipment:** the fish loses 2 health every 10 seconds (reduced from 5).
- **Equipment installed:** each individual food restores 5 health, a small increment per feeding, up to 100.

### Where the bonus applies
- **Passive income** (every 60 seconds): each fish in the tank earns 2 coins plus its bonus.
- **Feeding:** the feed reward is `(2 + bonus) × hunger restored / 20`.

### Examples

| Fish | Installed | Bonus per income tick |
|------|-----------|----------------------:|
| Goldfish (10) | Basic Filter (tier 1) | 0.2 |
| Octopus (100) | Thermometer (tier 1) | 2 |
| Shark (1000) | Ultra Filter (tier 3) | 60 |

---

## AI Usage

**Pranav Gusain 222060487**

I used generative AI tools for targeted tasks during development while keeping full ownership of the design and code:

- **Test setup:** Generated repetitive test fixtures and sample inputs faster.
- **Code feedback:** Checked alternative ways to structure loops, JavaFX layouts, and resource cleanup.
- **Manual verification:** Reviewed, edited, and tested every AI suggestion against JavaFX behavior, team conventions, and our automated test suite before merging.

---

## Patterns in Codespace

### UI Factory
- File: *src/main/java/com/aquaterra/ui/uiFactory.java*
- Overview: Static factory methods create JavaFX controls. Methods include **label(String)** and **button(String, Runnable)**.
- Usage:
    - **InventoryView** creates *statsLabel*, *messageLabel*, empty state text, and action buttons for *Add to tank*, *Sell*, and *Install*.
    - **ShopView**, **HomeView**, and **SceneNavigator** follow the same pattern.
