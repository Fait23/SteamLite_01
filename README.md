# Steam Lite — Digital Game Distribution Platform

Full-stack web application inspired by the Steam Store, built with Java 25, Spring Boot 4.2.0, Spring Security, PostgreSQL 16, and Thymeleaf. The platform provides a digital game storefront with server-side filtering and pagination, authentication with role-based access control, a virtual wallet with demo top-ups and promo codes, atomic game purchasing, a personal library and wishlist, user reviews with automatic rating recalculation, and an admin console.

---

## Tech Stack

* Backend: Java 25, Spring Boot 4.2.0 (Spring Web MVC, Spring Security, Spring Data JDBC / JdbcTemplate, Jakarta Validation)
* Database: PostgreSQL 16 (production / Docker Compose) and H2 In-Memory in PostgreSQL compatibility mode (tests)
* Frontend: Thymeleaf, Bootstrap 5.3, custom Steam-inspired dark theme (steam-theme.css), Vanilla JavaScript
* Build & Deployment: Maven Wrapper (mvnw / mvnw.cmd), Docker, Docker Compose

---

## Database Architecture

Schema initialization is handled by src/main/resources/schema.sql and contains 9 relational tables:

1. **publishers** — game studios and publishers (1:N with games).
2. **games** — multi-platform catalog (PC, CONSOLE, MOBILE) with discounts, approval status (APPROVED / PENDING), media URLs, and platform-specific specs (ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb).
3. **users** — accounts with BCrypt password hashes, wallet balance (DECIMAL(12,2)), and role (USER / ADMIN).
4. **wallet_transactions** — wallet top-up history (CARD with last 4 digits only, or PROMO with one-time uniqueness per user).
5. **user_library** — junction table (N:M between users and games) storing purchased licenses and purchase prices.
6. **purchase_transactions** — ledger of completed game purchases (UNIQUE (user_id, game_id)).
7. **wishlist** — junction table (N:M) for saved games.
8. **reviews** — user reviews (score 1–10 internally, displayed as 1–5 stars) with automatic recalculation of the game's average rating.
9. **seed_markers** — idempotent seed tracking table.

---

## Key Features

* **Authentication & Security (SecurityConfig, AuthenticationController):**
  * Session-based login by email and password, registration (always assigns USER role), and BCrypt hashing.
  * Role-based access: /admin/** and mutating /api/games/** endpoints require ROLE_ADMIN.
  * CSRF protection, HttpOnly / SameSite=Lax session cookies, and session ID rotation on login.
* **Storefront (/, /store):**
  * Featured carousel, top discounted offers, platform filter (ALL, PC, CONSOLE, MOBILE), genre filter, free/discounted toggles, live search, sorting (featured, price-asc, price-desc, rating-desc, newest), and server-side pagination (12 items per page).
* **Game Details (/store/game/{id}):**
  * Screenshot gallery with local SVG fallback (/images/screenshot-placeholder.svg), platform specs, similar games, wishlist toggle, purchase action, and user reviews.
* **Wallet & Transactions (/store/wallet, /transactions):**
  * Demo top-ups from $1 to $500 via card (last 4 digits preview only) or one-time promo code WELCOME20 (+$20 bonus).
  * Unified transaction history combining top-ups and game purchases.
* **Atomic Purchases & Library (/store/library, /store/buy/{gameId}):**
  * @Transactional purchase flow with conditional balance debit (balance >= amount) to prevent overspending and duplicate purchases under concurrent requests.
* **Admin Console (/admin):**
  * Analytics summary (total games, approved count, licenses sold, total revenue, developer revenue share).
  * Full game CRUD with dynamic platform-specific fields, APPROVED / PENDING moderation toggle, and publisher registration.
* **REST API (/api/games):**
  * Public GET /api/games and GET /api/games/{id}; admin-only POST, PUT, DELETE with centralized @ControllerAdvice error handling.

---

## Running with Docker Compose

1. Create a local .env file from the example:
   ```powershell
   Copy-Item .env.example .env
   ```
   
2. Build and start PostgreSQL 16 + the application:
  ```powershell
   docker compose build
   docker compose up -d
   ```
3. Check status and logs:
   ```powershell
   docker compose ps
   docker compose logs -f app
   ```
4. Open the application at http://localhost:8080.
5. Stop services:
   ```powershell
   docker compose down      # keeps postgres_data volume
   docker compose down -v   # deletes database volume
   ```
> Note: Changing DB_USERNAME or DB_PASSWORD in .env after the first start does not update credentials inside an already initialized postgres_data volume.

---

## Running Locally with Maven

If you have PostgreSQL 16 running locally on localhost:5432 with database steamlite_db:
 ```powershell
.\mvnw.cmd spring-boot:run
```
On Linux / macOS:
 ```powershell
./mvnw spring-boot:run
```
---

## Demo Accounts (Seeded on Startup)

Passwords are encoded by SeedAccountInitializer when placeholder hashes are present:

| Role | Email | Password |
| :--- | :--- | :--- |
| USER | daniar@alatoo.edu.kg | User123! |
| USER | alex@example.com | User123! |
| ADMIN | admin@steamlite.com | Admin123! |

---

## Running Tests

Tests use an isolated in-memory H2 database in PostgreSQL mode (src/test/resources/application.properties):
```powershell
.\mvnw.cmd test
```
Key integration test suites:
* AtomicPurchaseIntegrationTests — verifies concurrent purchases cannot overspend or duplicate library entries.
* SecurityWalletIntegrationTests — verifies registration, RBAC, logout, CSRF purchase flow, promo code uniqueness, and wallet updates.
* PostgresDatabaseInitializationTests — verifies idempotent schema and seed initialization in PostgreSQL mode.
