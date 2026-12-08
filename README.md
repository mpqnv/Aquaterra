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

Automated testing is implemented using JUnit 5 to verify gameplay mechanics, inventory management, store operations, equipment functionality, and data persistence

| Requirement | Test Class | Test Method |
|---|---|---|
| Purchasing a fish updates the inventory, store, and balance | GameServiceTest | `buyMovesFishFromStoreToInventoryAndChargesMoney()` |
| Purchasing fails when funds are insufficient | GameServiceTest | `buyFailsWithoutMoney()` |
| Only owned fish can be placed in the aquarium | GameServiceTest | `moveToAquariumRequiresOwnership()` |
| Feeding consumes food and restores hunger | GameServiceTest | `feedConsumesFoodAndRaisesHunger()` |
| Feeding rewards the player with coins | GameServiceTest | `feedingWithRequiredEquipmentEarnsBonus()` |
| Feeding rewards the player are proportional to hunger restored| GameServiceTest |`feedingRestoresHealthOnlyWithRequiredEquipment()` |
| Installing equipment removes it from the inventory | GameServiceTest | `placeEquipmentInstallsAndConsumesItem()` |
| Selling a fish returns half its price and removes it from the aquarium and inventory | GameServiceTest | `sellFishPaysHalfPriceAndRemovesFish()` |
| The store automatically restocks when its countdown reaches zero | GameServiceTest | `storeRestocksWhenCountdownReachesZero()` |
| Installed equipment is not offered again after restocking | GameServiceTest | `storeDoesNotReofferInstalledEquipmentAfterRestock()` |
| Resetting the store refreshes available products | GameServiceTest | `resetStoreRestocksCatalog()` |
| Player currency and food inventory are preserved after saving and loading | SaveServiceTest | `savesAndLoadsInventory()` |
| Equipment bonuses scale with fish value and equipment tier | GameServiceTest | `equipmentBonusScalesWithFishValue()` |
| Purchasing a fish updates the inventory, store, and balance | GameServiceTest | `buyMovesFishFromStoreToInventoryAndChargesMoney()` |
| Feeding rewards the player with coins | GameServiceTest | `feedingEarnsCoinsForHungerRestored()` |
| Feeding rewards are proportional to hunger restored | GameServiceTest | `feedingAlmostFullFishPaysProportionally()` |

#### Test Results

Run the full test suite:
```bash ./mvnw clean test```

On Windows Powershell:
```powershell ./mvnw.cmd clean test```

<img width="700" height="250" alt="image" src="https://github.com/user-attachments/assets/a3fe6e78-7772-458e-875f-f9fbf6fb760b" />


#### Testing Limitations
Additional test coverage could include hunger and health timers, fish death, corrupted save files, and GUI interactions


### 8. Design Rationale
- Why `GameService` is the single entry point for the UI
- Why factories create products
- See [Patterns in Codespace](#patterns-in-codespace)
- ## Trade-offs and Alternatives Considered

- **Centralised game actions:** `GameService` keeps action validation and feedback in one place. Calling model methods directly from each view would require fewer layers, but could duplicate checks across screens.

- **Product factories:** Factories centralise product creation, UUID generation, and default values. Direct constructor calls are simpler for individual objects, while factories make shared creation rules easier to update.

- **Periodic UI updates:** The fish status display refreshes every 500 milliseconds. This works with the existing model, but introduces a small display delay. JavaFX observable properties could update controls immediately, though they would require additional model changes.

- **Hover-visible status bars:** Showing bars on hover reduces visual clutter. Always-visible bars would make every fish’s condition easier to monitor at once.

- **Shared music player:** Reusing one player allows music to continue between pages. Creating a player each time the page opens would simplify page ownership, but could restart the track and require more resource cleanup.

- **Fixed food packs:** A standard price and quantity keep food creation straightforward. Configurable pack sizes would offer more variety but require additional product settings and UI choices.


---

## Equipment Coin Modifiers

Each fish species requires one piece of equipment to stay healthy. A fish without it loses health over time. A fish with it installed earns a **coin bonus** proportional to its own coin value.

### Required equipment per species

| Species | Coin value | Required equipment |
|---------|-----------:|--------------------|
| Betta Fish | 5 | Water Heater |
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

**Aaden Liu 222274856**

I used OpenAI ChatGPT for ideas and debugging during the development of my code:

- **Implementation assistance:** Explored possible implementations for save/load features, fish hunger and health timers, and equipment-related health deterioration
- **Testing:** Used to debug tests by resolving inconsistencies between expected and actual behaviour
- **Manual verification:** Reviewed and adapted AI suggestions against my own code. Debugged my implementations through code review and testing

**Syed Ashad Hassan Rizvi 22035752**

I used Claude (Anthropic) for explanations, debugging, and drafting code that I reviewed and integrated:

- **Implementation assistance:** Drafted the tiered equipment system (slots and tiers), the store's duplicate-product check, the feeding reward and 60-second passive income, the equipment-damage check in the timer, the timed shop restock with a countdown in the shop page, and the 3-per-row fish grid layout
- **Debugging:** Helped diagnose a Git merge conflict, compile errors after the equipment refactor, and a Maven build failure caused by a JDK version mismatch
- **Testing:** Helped write tests for the feeding rewards, the store re-offering installed equipment, and the timed restock
- **Manual verification:** Reviewed and adapted suggestions against our existing code and teammates' work, compiled and ran the full test suite (`./mvnw test`), and played the game to check the behaviour

**John Yildirim 221250998**

I used ChatGPT to support my work on the fish food factory, music player, and fish status display:

- **Code drafting and implementation:** ChatGPT helped draft and implement food-pack creation, JavaFX playback controls, and hover-visible health and hunger bars.
- **Code explanations:** ChatGPT helped me understand input validation, UUID generation, event handlers, and automatic bar updates.
- **Review and adaptation:** I reviewed the suggestions and requested changes to fit our project structure and the features I was implementing.

---

## Patterns in Codespace

### UI Factory
- File: *src/main/java/com/aquaterra/ui/uiFactory.java*
- Overview: Static factory methods create JavaFX controls. Methods include **label(String)** and **button(String, Runnable)**.
- Usage:
    - **InventoryView** creates *statsLabel*, *messageLabel*, empty state text, and action buttons for *Add to tank*, *Sell*, and *Install*.
    - **ShopView**, **HomeView**, and **SceneNavigator** follow the same pattern.

## Test Results
