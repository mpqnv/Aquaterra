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
- Packages: `ui`, `model`, `store`, and the `GameService` / `GameState` entry points
- Class responsibilities (one short line per class, aiming for cohesive classes)
- _TODO: confirm the list of classes and their responsibilities_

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

## Patterns in Codespace

### UI Factory
- File: *src/main/java/com/aquaterra/ui/uiFactory.java*
- Overview: Static factory methods create JavaFX controls. Methods include **label(String)** and **button(String, Runnable)**.
- Usage:
    - **InventoryView** creates *statsLabel*, *messageLabel*, empty state text, and action buttons for *Add to tank*, *Sell*, and *Install*.
    - **ShopView**, **HomeView**, and **SceneNavigator** follow the same pattern.
