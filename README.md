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
