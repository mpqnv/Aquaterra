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
#### Player Action Failures

| Action | Failure case | Message |
| --- | --- | --- |
| Buy | No product selected | `Nothing selected.` |
| Buy | Insufficient coins | `Not enough coins.` |
| Buy | Product unavailable or rejected by inventory | `This item is no longer available.` |
| Move fish | Fish is null or not owned | `You don't own this fish.` |
| Move fish | Fish is already placed | `Fish is already in the aquarium.` |
| Move fish | Aquarium rejects placement | `The aquarium is full.` |
| Install equipment | Equipment is null or not owned | `You don't own this equipment.` |
| Install equipment | Equipment type is missing | `This equipment can't be installed.` |
| Install equipment | Required tier or a higher tier is already installed | `<equipment name> is already installed.` |
| Feed | Fish is null or not placed | `Fish must be in the aquarium.` |
| Feed | Fish has zero health | `Fish is dead.` |
| Feed | Hunger reserve is already full | `<fish name> is not hungry.` |
| Feed | No food remains | `No fish food left.` |
| Sell | Fish is null or not owned | `You don't own this fish.` |

#### Validation and Storage Errors

| Failure case | Exception | Message |
| --- | --- | --- |
| Product ID is null or blank | `IllegalArgumentException` | `ID cannot be blank` |
| Product price is negative | `IllegalArgumentException` | `Price cannot be negative` |
| Fish food price is infinity or NaN | `IllegalArgumentException` | `Invalid price` |
| Fish food quantity is zero or negative | `IllegalArgumentException` | `Quantity must be positive` |
| Starting money is negative | `IllegalArgumentException` | `Money cannot be negative` |
| Starting food is negative | `IllegalArgumentException` | `Fish food cannot be negative` |
| Equipment type is null | `IllegalArgumentException` | `Equipment type cannot be null` |
| Null product added to `Store` | `IllegalArgumentException` | `product is not properly defined` |
| Duplicate product ID added to `Store` | `IllegalArgumentException` | `Duplicate product ID` |
| Null fish added to `Aquarium` | `NullPointerException` | `Fish must not be null` |
| Saved data fails restoration validation | `IOException` | `Invalid save data.` |
| File reading, JSON parsing, or writing fails | `IOException` | Message supplied by the file or JSON operation. |

#### Music Errors

| Failure case | Displayed message |
| --- | --- |
| Music resource is missing | `Music file could not be found.` |
| Media loading fails | `Unable to load this music file.` |
| Media playback reports an error | `Unable to play this music file.` |

#### Failures Reported Through Return Values

- `Inventory.addProduct()` returns `false` for null or unsupported products, duplicate fish/equipment IDs, or an equipment tier already purchased or exceeded.
- `Inventory.useFishFood()` returns `false` when no food remains.
- `Aquarium.addFish()` returns `false` when the aquarium is full or the fish is already placed.
- Removal methods return `false` when the requested item is absent.
- `StoreService.buyProduct()` returns `null` when its arguments, product availability, balance, or inventory acceptance prevent the purchase.
- `Store.getProductByID()` returns `null` when no matching product is found.
- A missing fish image is skipped while the fish’s name and status information remain available.

### 3. API Contracts (Javadoc)
- Public methods of `GameService`, `Inventory`, `StoreService`, and `Aquarium`
- Preconditions, return values, and failure behavior

<img width="1210" height="378" alt="image" src="https://github.com/user-attachments/assets/304119fe-b4c4-442f-9d52-610e03935cb9" />



Generate the Javadoc with `./mvnw javadoc:javadoc` (on Windows PowerShell, `.\mvnw.cmd javadoc:javadoc`).

**Result:** `BUILD SUCCESS` (about 3 seconds). The HTML is written to `target/reports/apidocs/`; open `index.html` to browse it.


### 4. UML Diagrams
- Class diagram (model and service layers)
- Sequence diagram (e.g. buying an item from the shop)
  
`Fish`, `Equipment` and `FishFood` are all products. The enums hold the fixed facts about each kind of fish and equipment, and the factories build the products.
 
```mermaid
classDiagram
    direction TB
 
    class Product {
        <<abstract>>
        -String id
        -double price
        +getId() String
        +getPrice() double
        +getType() Class
    }
 
    class Fish {
        -FishSpecies species
        -String name
        -boolean inAquarium
        -double health
        -double hunger
        +getSpecies() FishSpecies
        +getName() String
        +setName(String name)
        +getHealth() double
        +setHealth(double health)
        +getHunger() double
        +setHunger(double hunger)
        +getInAquarium() boolean
        +setInAquarium(boolean inAquarium)
    }
 
    class Equipment {
        -EquipmentTypes equipmentType
        +getEquipmentType() EquipmentTypes
        +getName() String
        +getSlot() Slot
        +getTier() int
    }
 
    class FishFood {
        -int quantity
        +getQuantity() int
    }
 
    class FishSpecies {
        <<enumeration>>
        -String speciesName
        -double price
        -String avatarPath
        -EquipmentTypes equipment
        +getSpeciesName() String
        +getPrice() double
        +getAvatarPath() String
        +getReqEquipment() Optional~EquipmentTypes~
    }
 
    class EquipmentTypes {
        <<enumeration>>
        -String equipmentName
        -Slot slot
        -int tier
        -double price
        -String avatarPath
        +getNextTier() EquipmentTypes
        +find(Slot slot, int tier) EquipmentTypes
        +getEquipmentName() String
        +getSlot() Slot
        +getTier() int
        +getPrice() double
        +getAvatarPath() String
    }
 
    class Slot {
        <<enumeration>>
        FILTER
        HEATER
        AIRPUMP
        AUTOFEEDER
        LIGHT
        CONDITIONER
        THERMOMETER
    }
 
    class FishFactory {
        +createRandomFish() Fish
    }
 
    class EquipmentFactory {
        +createEquipment(EquipmentTypes type) Equipment
        +createRandomEquipment() Equipment
    }
 
    class FishFoodFactory {
        +createFishFood() FishFood
    }
 
    Product <|-- Fish
    Product <|-- Equipment
    Product <|-- FishFood
    Fish --> FishSpecies : species
    Equipment --> EquipmentTypes : equipmentType
    FishSpecies --> "0..1" EquipmentTypes : requires
    EquipmentTypes --> Slot : slot
    FishFactory ..> Fish : creates
    EquipmentFactory ..> Equipment : creates
    FishFoodFactory ..> FishFood : creates
```
 
### Class diagram: service layer (game state and rules)
 
`GameService` is the single entry point for player actions. `GameState` holds the shared objects, and `Timer` advances the game once per second.
`Product`, `Fish` and `Equipment` appear here as empty boxes because they are drawn in full in the model diagram above.
 
```mermaid
classDiagram
    direction TB
 
    class GameService {
        +double FEED_AMOUNT
        +double SELL_RATIO
        +double COINS_PER_FEED
        +buy(Product product) Result
        +moveToAquarium(Fish fish) Result
        +placeEquipment(Equipment equipment) Result
        +feed(Fish fish) Result
        +sellFish(Fish fish) Result
        +resetStore() Result
        +getState() GameState
    }
 
    class Result {
        <<record>>
        boolean success
        String message
    }
 
    class GameState {
        -Inventory inventory
        -Aquarium aquarium
        -StoreService store
        +getInventory() Inventory
        +getAquarium() Aquarium
        +getStore() StoreService
        +removeDeadFish(Fish fish)
    }
 
    class Timer {
        -int incomeSec
        +start()
        +stop()
        +tick()
    }
 
    class StoreService {
        +int RESTOCK_INTERVAL
        -List~Product~ catalog
        -int secondsUntilRestock
        +buyProduct(Inventory inventory, Product product) Product
        +tick(Inventory inventory)
        +resetStore(Inventory inventory)
        +getSecondsUntilRestock() int
        +getAvailableProducts() List~Product~
        +removeProduct(Product product) boolean
    }
 
    class Inventory {
        -int fishFood
        -double money
        -List~Fish~ ownedFish
        -List~Equipment~ ownedEquipment
        -Map~Slot,EquipmentTypes~ bestOwned
        +addProduct(Product product) boolean
        +removeFish(Fish fish) boolean
        +removeEquipment(Equipment equipment) boolean
        +getOwnedFish() List~Fish~
        +getOwnedEquipment() List~Equipment~
        +getInstalled(Slot slot) EquipmentTypes
        +useFishFood() boolean
        +addFishFood(int amount)
        +getFishFood() int
        +getMoney() double
        +setMoney(double money)
    }
 
    class Aquarium {
        -int capacity
        -List~Fish~ fish
        -List~EquipmentTypes~ equipmentList
        +addFish(Fish newFish) boolean
        +removeFish(Fish existingFish) boolean
        +isFull() boolean
        +getFish() List~Fish~
        +getCapacity() int
        +addEquipment(EquipmentTypes newEquipment)
        +checkForEquipment(EquipmentTypes equipment) boolean
    }
 
    GameService --> GameState : uses
    GameService ..> Result : returns
    GameState *-- Inventory
    GameState *-- Aquarium
    GameState *-- StoreService
    Timer --> GameState : ticks
    StoreService ..> Inventory : charges and fills
    StoreService o-- Product : catalog
    Inventory o-- Fish
    Inventory o-- Equipment
    Aquarium o-- Fish
```
 
### Sequence diagram: buying an item from the shop
 
This shows what happens when the player clicks Buy, including the ways the purchase can fail. A failed purchase never takes coins.
 
```mermaid
sequenceDiagram
    actor Player
    participant ShopView
    participant GameService
    participant StoreService
    participant Inventory
 
    Player->>ShopView: clicks Buy
    ShopView->>GameService: buy(product)
 
    alt product is null
        GameService-->>ShopView: Result(false, Nothing selected.)
    else not enough coins
        GameService->>Inventory: getMoney()
        Inventory-->>GameService: money
        GameService-->>ShopView: Result(false, Not enough coins.)
    else the player can afford it
        GameService->>StoreService: buyProduct(inventory, product)
 
        alt product is no longer in the shop
            StoreService-->>GameService: null
            GameService-->>ShopView: Result(false, This item is no longer available.)
        else product is still in the shop
            StoreService->>Inventory: addProduct(product)
 
            alt inventory refuses it, for example a tier already owned
                Inventory-->>StoreService: false
                StoreService-->>GameService: null
                GameService-->>ShopView: Result(false, This item is no longer available.)
            else inventory accepts it
                Inventory-->>StoreService: true
                StoreService->>Inventory: setMoney(money minus price)
                StoreService->>StoreService: remove product from the catalog (fish food stays)
                StoreService->>StoreService: if equipment, stock the next tier
                StoreService-->>GameService: product
                GameService-->>ShopView: Result(true, Purchased for N coins.)
            end
        end
    end
 
    ShopView-->>Player: shows the message and redraws the list
```

### 5. Build and Run
- See [Get Started](#get-started)

### 6. Sample Data
- Starting state: 15 coins, 5 fish food, an empty aquarium, no equipment
- Store catalog: 3 random fish, one equipment item per slot, and fish food

Fish species available in the catalog (prices are in coins):

| Species | Price | Required equipment |
|---|---:|---|
| Goldfish | 10 | Basic Filter |
| Sea Horse | 75 | Auto Feeder |
| Yellow Tang | 30 | LED Light |
| Betta Fish | 5 | Water Heater |
| Octopus | 100 | Thermometer |
| Shark | 1,000 | Ultra Filter |
| Clownfish | 25 | Water Conditioner |

Equipment available in the catalog (prices are in coins):

| Equipment | Slot | Tier | Price |
|---|---|---:|---:|
| Basic Filter | Filter | 1 | 15 |
| Cooler Filter | Filter | 2 | 40 |
| Ultra Filter | Filter | 3 | 100 |
| Water Heater | Heater | 1 | 20 |
| Advanced Heater | Heater | 2 | 55 |
| Air Pump | Air pump | 1 | 12 |
| Auto Feeder | Auto feeder | 1 | 30 |
| LED Light | Light | 1 | 18 |
| Water Conditioner | Conditioner | 1 | 8 |
| Thermometer | Thermometer | 1 | 6 |

Each fish food pack costs 5 coins and adds 10 units of food. The initial store stock contains three randomly selected fish, one tier-1 equipment item per slot, and one fish food pack.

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
- #### Trade-offs and Alternatives Considered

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

**Alper Diker [222432124]**

I used Google Gemini for visual asset generation, JavaFX UI styling, and debugging during development while maintaining full ownership of the final implementation:

- **Asset generation and styling:** Generated Frutiger Aero visual assets (including the goldfish logo, aquarium UI icons, buttons, and fish food graphics) and iterated on aquaterra.css styling and JavaFX UI layouts across AquariumView, HomeView, InventoryView, and ShopView.
- **Implementation and debugging:** Explored fixes for JavaFX layout clipping, overlapping panels, audio integration (bootup.mp3, underwater.wav, click/feed sound effects), Maven build execution (./mvnw clean javafx:run), and concurrency safety in the game timer loop.
- **Manual verification:** Reviewed, edited, and tested all AI-assisted CSS, layout, and code changes locally, verified asset transparency and alignment, and ran ./mvnw test and full gameplay checks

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

**Tony Lam 222417505**

I used Google Gemini for explainations and debugging during my development:

- **Code explainations:** Helped explain how certain processes worked regarding JavaFX UI and overall general structure.
- **Debugging:** Helped identify a Maven build failure through a corrupted environment variable preventing compiling.


---

## Patterns in Codespace

### UI Factory
- File: *src/main/java/com/aquaterra/ui/uiFactory.java*
- Overview: Static factory methods create JavaFX controls. Methods include **label(String)** and **button(String, Runnable)**.
- Usage:
    - **InventoryView** creates *statsLabel*, *messageLabel*, empty state text, and action buttons for *Add to tank*, *Sell*, and *Install*.
    - **ShopView**, **HomeView**, and **SceneNavigator** follow the same pattern.


