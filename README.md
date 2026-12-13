# Restaurant Management

## Description
A Java/Spring web application for managing a restaurant: menu items, staff members (chefs and servers), tables, orders, customers, and bills.

The project is built around a clean layered architecture that supports **three interchangeable persistence modes** — **In-Memory**, **JSON File Storage**, and **Relational Database (JPA/SQL)** — without changing business logic or controllers, alongside a **two-tier validation architecture** combining **Jakarta Bean Validation** on domain models with a custom **`BusinessValidationException`** in the service layer, and **dynamic multi-criteria filtering & sorting** across entity views.


## Technologies
- Java 25
- Spring Boot (Spring MVC, Spring Data JPA, Jakarta Bean Validation)
- Thymeleaf
- Jackson (JSON file persistence)
- Relational Database (SQL / JPA)


## Project Structure
- `model` – domain entities (`Staff`, `Server`, `Chef`, `MenuItem`, `Bill`, `Customer`, `Order`, `Table`, `OrderLine`, `OrderAssignment`) with Jakarta Bean Validation annotations (`@NotBlank`, `@NotNull`, `@Positive`, `@Min`, `@Max`, `@Valid`, etc.)
- `repository` – data access layer supporting in-memory, JSON file, and database persistence behind a unified `IRepository<T>` contract
- `exception` – custom `BusinessValidationException` carrying an optional target `field` name for precise UI error binding
- `service` – business logic, state transitions, relational integrity validation, and dynamic filtering/sorting (`StaffService`, `ChefService`, `ServerService`, `CustomerService`, `TableService`, `MenuItemService`, `OrderService`, `BillService`)
- `controller` – Spring MVC controllers handling HTTP requests, storage mode selection, query parameters for filtering/sorting, `BindingResult` errors, and `RedirectAttributes` flash messages
- `src/main/resources/templates` – Thymeleaf views (a home mode-selection page, shared `fragments/navbar.html`, and one folder per entity containing `index.html`, `form.html`, and `details.html`)
- `src/main/resources/data` – JSON seed/storage files used in file-based mode


## SOLID Principles
- **Single Responsibility (SRP):** Each layer has a single reason to change. Repositories only handle persistence, services enforce business rules, cross-entity constraints, and filtering/sorting logic, and controllers only manage HTTP routing and view selection.
- **Open/Closed (OCP):** Generic CRUD operations live in reusable base repositories (`InMemoryRepository<T>`, `InFileRepository<T>`, and the database repository layer). Adding a new entity or storage backend requires extending the abstraction rather than rewriting existing service or controller logic.
- **Liskov Substitution (LSP):** All concrete repositories implement `IRepository<T>` and honor the same behavioral contract (`save`, `findById`, `findAll`, `delete`), allowing any storage implementation to be substituted transparently.
- **Dependency Inversion (DIP):** High-level modules (`service`) depend on repository abstractions rather than storage details, isolating the domain rules from how data is physically stored.


## Architecture & The 3-Mode Persistence Switch

The application is built on a strict four-layer architecture:
`controller -> service -> repository -> model`

### 1. Why We Designed the Switch Without Restructuring the Existing Codebase
When extending the application from a single storage mechanism to supporting **three different persistence modes** (In-Memory, JSON Files, and Database), we faced two architectural choices:
- **Option A (Heavy Refactoring):** Rewrite the project into separate microservices, duplicate services/controllers per storage type, or force the user to restart the server with different Spring profiles and configuration files every time they want to switch modes.
- **Option B (Non-Invasive Extension Over Existing Layers — Our Choice):** Preserve the existing `controller -> service -> repository -> model` structure intact and introduce the storage switch cleanly at the **repository boundary**, driven by a single entry point on the Home page (`/`).

#### Why Option B was the right architectural decision:
1. **Minimal Disruption to Existing Code:** All existing entity classes (`model`), business validation services (`service`), web controllers (`controller`), and Thymeleaf templates (`templates`) were already cleanly decoupled from storage details. By keeping the exact same method signatures and `IRepository<T>` contract, we avoided touching hundreds of lines of working business and UI code.
2. **Write Business Rules Once, Run Everywhere:** Complex rules — such as checking whether a table is `OCCUPIED`, preventing deletion or price changes of referenced menu items, or validating order-to-bill transitions — live exclusively in the `service` layer. Regardless of which storage mode is selected, the exact same service classes execute the exact same validations.
3. **Runtime Flexibility Without Recompilation:** Instead of requiring code edits (changing `extends InMemoryRepository` to `extends InFileRepository` in every repository class and recompiling) or editing `application.properties` manually, the user chooses the persistence backend directly from the browser on startup.
4. **Zero Code Duplication:** We did not duplicate controllers (`/inmemory/order`, `/json/order`, `/db/order`) or HTML views. One set of URLs (`/order`, `/customer`, `/bill`, etc.) and one set of Thymeleaf templates serve all three persistence backends transparently.

---

### 2. How the Switch Works Internally
1. **Unified Repository Contract (`IRepository<T>`):**
   - Every entity repository exposes the same CRUD operations (`save`, `findById`, `findAll`, `delete`) and domain-specific queries (such as `findByNumber` or `findByOrderId`), hiding whether data lives in a Java collection, a `.json` file, or a relational database table.
2. **Entry-Point Selection (`GET /` → `POST /`):**
   - When the application starts, no storage mode is active yet. Visiting `http://localhost:8080/` displays the **Home / Storage Mode Selection page**, offering three choices: **In-Memory**, **JSON Files**, or **Database**.
3. **Delegation & Automatic Redirect to `/order`:**
   - Once the user submits their choice, the active persistence strategy is bound and locked, and the application **immediately redirects to `/order`** (the main operational hub of the restaurant).
4. **Persistent Navigation Without Mode Switching (`fragments/navbar`):**
   - Every operational page renders the shared **navigation bar (`fragments/navbar :: navbar`)** at the top, allowing fast navigation between `Customer`, `Table`, `Menu Item`, `Chef`, `Server`, `Order`, and `Bill`. The navbar intentionally excludes any storage-mode selector so the user operates safely within the chosen backend.

---

### 3. Why the Chosen Mode Is Locked Once Selected
Once a storage mode is selected on the Home page, **it is locked for the entire active session/runtime**, and the user **cannot switch to another storage mode** without restarting the application. Even if the user manually types `http://localhost:8080/` in the browser address bar, the controller detects that a mode is already locked and **automatically redirects them back to `/order`**.

#### Technical reasons for enforcing this lock:
1. **Preventing Split-Brain & Broken Foreign Keys:** Each storage backend maintains its own completely separate dataset (RAM lists vs. JSON files on disk vs. SQL database tables). If a user created a `Customer` and a `Table` in *In-Memory* mode, switched to *JSON Files* mid-session, and tried to create an `Order`, the order would reference IDs that do not exist in the JSON files, corrupting relational integrity.
2. **Single Source of Truth for State Machines:** Restaurant entities depend on strict lifecycle transitions (`Table`: `FREE` ↔ `OCCUPIED`; `Staff`: `FREE` ↔ `BUSY`; `Order`: `OPEN` → `CLOSED`; `Bill`: unpaid/open → paid/closed). Locking the storage mode ensures that every service check reads and updates the exact same data store.
3. **Consistent ID Generation:** In JSON mode, ID counters synchronize past the highest existing ID loaded from disk; in Database mode, primary keys are managed by the database; in In-Memory mode, counters start fresh in RAM. Preventing mid-session switching eliminates ID collisions across backends.
4. **Clean Restart Semantics:** To test or work in a different persistence mode, restarting the application guarantees that all repositories initialize cleanly from scratch on the newly chosen storage engine.

---

### 4. Detailed Comparison of the 3 Persistence Modes

| Feature | 1. In-Memory (`InMemoryRepository`) | 2. JSON Files (`InFileRepository`) | 3. Database (`DB / JPA Repository`) |
| :--- | :--- | :--- | :--- |
| **Underlying Storage** | Java collections (`List` / `Map`) in RAM | `.json` files in `src/main/resources/data/` | Relational Database tables (SQL / ORM) |
| **Persistence Across Restarts** | No — resets to initial state on shutdown | Yes — rewritten on every `save`, `update`, `delete` | Yes — persisted transactionally in DB |
| **Setup Required** | None | None (uses local project JSON files) | Database connection & schema configuration |
| **Business Validations** | Enforced identically by `service` layer | Enforced identically by `service` layer | Enforced identically by `service` layer |
| **Best Use Case** | Quick testing & clean-slate demos | Offline local persistence with readable data | Production deployment & relational querying |


## Two-Tier Validation Architecture

To prevent invalid data from ever entering the system and avoid unhandled *Whitelabel Error Pages*, validation is split into two distinct, complementary tiers — **Declarative Field Validation** at the model/controller boundary and **Semantic Business Validation** in the service layer.

---

### Tier 1: Declarative Field / Syntactic Validation (`Jakarta Bean Validation` + `@Valid` + `BindingResult`)
This first line of defense validates the **format, presence, and numeric bounds of individual input fields** before any business logic or database/file operation executes.

- **How it is defined (`model` layer):**
  - Entity fields are annotated directly with Jakarta Validation constraints such as `@NotBlank` (for names, specializations, designations, or required IDs), `@NotNull`, `@Positive` / `@Min` / `@Max` (for prices, table seating capacities, discounts, and order line quantities), and `@Valid` on nested collections (`OrderLine` inside `Order`).
- **How it is triggered (`controller` layer):**
  - Form submission endpoints accept `@Valid @ModelAttribute(...)` followed immediately by `BindingResult bindingResult`, while explicitly preserving form mode state (`isEdit`) and sanitizing IDs on creation (`setId(null)`) so validation failures never switch a creation form into edit mode.
  - Spring automatically evaluates all field annotations upon form binding. If `bindingResult.hasErrors()` is `true`, the controller short-circuits immediately and re-renders `form.html` without calling the service layer.
- **How it is displayed (`Thymeleaf` templates):**
  - Each input field has a dedicated `<span th:if="${#fields.hasErrors('fieldName')}" th:errors="*{fieldName}">` right beneath it, alongside a general `"Please fix the errors below:"` indicator (`th:if="${#fields.hasErrors('*')}"`), preserving the user's entered values so they can fix typos immediately.

---

### Tier 2: Semantic / Business Rule Validation (`BusinessValidationException`)
Syntactic annotations alone cannot verify relationships across entities or application state (for example, whether a `customerId` actually exists in storage or whether a table is already `OCCUPIED`). Those rules belong in the `service` layer and are enforced through a dedicated custom exception: **`BusinessValidationException`**.

#### Why We Introduced `BusinessValidationException`
Catching a generic `RuntimeException` in controllers is risky because it masks unexpected technical bugs (such as `NullPointerException` or I/O errors) behind user-facing messages. By creating `BusinessValidationException extends RuntimeException`:
1. **Clean Separation of Concerns:** Controllers catch *only* `BusinessValidationException` for domain rule violations, letting genuine system errors surface properly.
2. **Field-Aware Error Reporting:** `BusinessValidationException` carries both a human-readable `message` and an optional `field` name (e.g., `"orderId"`, `"tableId"`, `"customerId"`, `"price"`, `"name"`, `"status"`), allowing the UI to attach service-level errors directly to the offending input field.
3. **Storage-Independent Enforcement:** Because `BusinessValidationException` is thrown strictly from the `service` layer, every business rule behaves identically in In-Memory, JSON, and Database modes.

#### What Rules Tier 2 Enforces
- **Referential Integrity on Delete:** Prevents deleting a `Customer`, `Table`, `MenuItem`, `Staff` (`Chef` / `Server`), or `Order` that is still referenced by active (`OPEN`) orders or paid (`CLOSED`) bills.
- **Existence & Uniqueness Checks:** Verifies that referenced IDs (`customerId`, `tableId`, `menuItemId`, `staffId`, `orderId`) exist and enforces case-insensitive uniqueness on entity names (e.g., menu items, staff, customers) before saving or updating.
- **Active-Order Price Protection:** Blocks changing the price of a `MenuItem` while it is part of an `OPEN` order so active bills remain consistent.
- **State & Lifecycle Rules:**
  - Prevents creating an order on an `OCCUPIED` table or assigning `BUSY` staff inappropriately.
  - Prevents setting a `BUSY` staff member to `FREE` while still assigned to an `OPEN` order.
  - Allows generating a `Bill` only for a non-empty `OPEN` order (and prevents duplicate bills per order); paying the bill (`POST /bill/{id}/pay`) closes the associated `Order` and frees its resources.
  - Treats any `Bill` linked to a `CLOSED` order (or whose order was deleted after closing, leaving `orderId` null/empty) as permanently **paid/closed**, forbidding reassignment to another order or deletion.

#### How Tier 2 Connects to the UI
- **On form submissions (`save` / `update`):** If `e.getField() != null`, the controller registers the error directly into Spring's `BindingResult` (`bindingResult.rejectValue(e.getField(), ...)`), so it renders inline beneath the corresponding `<input>` using the exact same `th:errors` mechanism as Tier 1. If `e.getField() == null`, it adds `businessError` to the `Model` to render a styled alert banner at the top of `form.html`.
- **On direct actions (`delete`, `pay`, etc.):** The controller passes `e.getMessage()` via `RedirectAttributes` (`addFlashAttribute("businessError", ...)`), displaying a styled error banner at the top of `index.html` after redirect.


## Dynamic Filtering & Sorting
To make operational views easy to navigate across larger datasets, entity list pages (`index.html`) support **server-side multi-criteria filtering and sorting** implemented in the `service` layer using Java `Comparator` pipelines:
- **Filter Controls (`GET /<entity>`):** Users can filter records by entity-specific attributes (e.g., partial case-insensitive search by name, ID, specialization, or designation; numeric min/max ranges for bill amounts or table seating capacity; and enum status filters such as `OPEN`/`CLOSED` or `FREE`/`OCCUPIED`), with a one-click **Reset** link.
- **Bidirectional Sorting (`sortBy` & `sortDir`):** Results can be sorted ascending (`asc`) or descending (`desc`) either from the filter bar dropdowns or by clicking directly on table column headers (with `▲` / `▼` direction indicators), while preserving active filter parameters across requests.


## Data Storage Details (JSON File Mode)
When running with `InFileRepository<T>`, each entity type is persisted in its own JSON file under `src/main/resources/data/`:
- Each file stores a JSON array seeded with sample records so every state (`FREE` vs. `OCCUPIED` tables, `OPEN` vs. `CLOSED` orders, `FREE` vs. `BUSY` staff) can be tested immediately in the UI.
- Files are loaded on startup and rewritten atomically on every create, update, or delete operation.
- Aggregate roots embed their owned children (`Order` embeds `orderLines` and `assignments`), while cross-entity references (`customerId`, `tableId`, `orderId`) are validated by the service layer before saving or deleting.
- Entity ID counters are synchronized past the highest existing ID loaded from disk to prevent ID collisions after a restart.


## Web Interface (Thymeleaf)
Every page shares a common navigation bar (`fragments/navbar :: navbar`) for switching between entities. Each entity has its own folder under `src/main/resources/templates/` with three views:
- `index.html` – displays a filter & sort bar, sortable column headers, all matching records in a table with **Details**, **Edit**, and **Delete** actions (plus **Pay Bill** on `/bill`), and a styled `businessError` banner for action errors.
- `form.html` – unified form driven by an explicit `isEdit` flag for creating (`POST /<entity>`) and editing (`POST /<entity>/edit`), showing both inline `th:errors` messages (from Tier 1 and field-targeted Tier 2 errors) and `businessError` alerts.
- `details.html` – read-only view displaying all fields and nested collections of a single entity.

### Request Lifecycle (Post/Redirect/Get)
1. **Mode Selection (`GET /` → `POST /`):** Selects and locks the active persistence backend, then redirects to `/order`. Subsequent `GET /` requests automatically redirect to `/order`.
2. **Listing, Filtering & Sorting (`GET /<entity>`):** Accepts optional query parameters (`sortBy`, `sortDir`, and entity-specific filters), queries the service, and renders `<entity>/index`.
3. **Creating (`GET /<entity>/new` → `POST /<entity>`):** Binds form inputs via `@ModelAttribute` with `isEdit = false`, runs Tier 1 (`@Valid`) and Tier 2 (`BusinessValidationException`) checks, and either re-renders `form.html` with errors or redirects to `/<entity>`.
4. **Viewing Details (`GET /<entity>/details/{id}`):** Loads the entity by `{id}` and renders `<entity>/details`.
5. **Editing (`GET /<entity>/edit/{id}` → `POST /<entity>/edit`):** Pre-populates `form.html` with `isEdit = true`, validates updates through `@Valid` and `service.update(...)`, and redirects on success.
6. **Deleting & Actions (`POST /<entity>/{id}/delete`, `POST /bill/{id}/pay`):** Checks referential integrity and state rules in the service; if `BusinessValidationException` is thrown, flashes `businessError` and redirects back to the list.

### Available Pages
The application runs on `http://localhost:8080`.

| Entity / View | List / Entry | New             | Details                  | Edit                  |
|---------------|--------------|-----------------|--------------------------|-----------------------|
| Mode Selector | `/`          | —               | —                        | —                     |
| Customer      | `/customer`  | `/customer/new` | `/customer/details/{id}` | `/customer/edit/{id}` |
| Table         | `/table`     | `/table/new`    | `/table/details/{id}`    | `/table/edit/{id}`    |
| Menu item     | `/menuItem`  | `/menuItem/new` | `/menuItem/details/{id}` | `/menuItem/edit/{id}` |
| Chef          | `/chef`      | `/chef/new`     | `/chef/details/{id}`     | `/chef/edit/{id}`     |
| Server        | `/server`    | `/server/new`   | `/server/details/{id}`   | `/server/edit/{id}`   |
| Order         | `/order`     | `/order/new`    | `/order/details/{id}`    | `/order/edit/{id}`    |
| Bill          | `/bill`      | `/bill/new`     | `/bill/details/{id}`     | `/bill/edit/{id}`     |

> **Recommended creation flow:** Create a **Customer**, a **Table**, **Menu Items**, and **Staff** first → create an **Order** (`OPEN`) referencing them → generate a **Bill** for the open order → pay the **Bill** (`POST /bill/{id}/pay`) to close the order and finalize the bill.


## How to Run
1. Clone the repository.
2. Open the project in IntelliJ IDEA (ensure JDK 25 is configured).
3. Run `RestaurantManagementAppApplication`.
4. Open `http://localhost:8080/` in your browser and select one of the three storage modes (**In-Memory**, **JSON Files**, or **Database**).
5. You will be automatically redirected to `http://localhost:8080/order`, from where you can use the top **navbar** to navigate across all entities (`Customer`, `Table`, `Menu Item`, `Chef`, `Server`, `Order`, `Bill`).Item`, `Chef`, `Server`, `Order`, `Bill`).


## Authors
- Sara Vlaicu
- Ana-Maria Malanca
