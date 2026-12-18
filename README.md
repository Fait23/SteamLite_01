# 🎮 Steam Lite — Digital Game Distribution Platform

Full-stack web application inspired by the Steam Store, built with Java 25 and Spring Boot 4.2.0. The platform simulates a digital game store featuring a customer storefront, user wallet and library management, a review system with automated rating recalculation, and an administrative dashboard.

---

## 🛠 Tech Stack

* Backend: Java, Spring Boot 4.2.0 (Spring Web MVC, Spring Data JDBC / JdbcTemplate, Jakarta Validation)
* Database: H2 In-Memory Relational Database (schema.sql & data.sql auto-initialization)
* Frontend: Thymeleaf, Bootstrap 5.3, Custom Steam Dark UI (steam-theme.css), Vanilla JavaScript
* Build Tool: Maven (mvnw)

---

## 🗄 Database Architecture (5 Relational Tables)

The database implements 1:N and N:M relationships with foreign keys, check constraints, and unique constraints:

1. **publishers** — Game studios and publishers (1:N with games).
2. **games** — Multi-platform catalog (PC, CONSOLE, MOBILE) with platform-specific specs (ram_gb, storage_gb, console_type, is_physical_disc, download_size_mb, has_iap), approval status (APPROVED / PENDING), and dynamic ratings.
3. **users** — Customer accounts with virtual wallet balances.
4. **user_library** — Junction table (N:M between users and games) storing purchased game licenses.
5. **reviews** — User ratings (1–10) and comments with automatic recalculation of the game's average score.

---

## ✨ Key Features

* **Customer Storefront (/store):**
  * Featured games hero carousel with auto-rotation.
  * Live client-side search, platform tabs (ALL, PC, CONSOLE, MOBILE), and sorting by rating/price.
  * Quick-View modal with real-time post-purchase balance calculation.
  * Account switcher, wallet top-up (+$50), transactional game purchasing, and personal library (/store/library).
  * Game details page (/store/game/{id}) with verified-owner reviews.
* **Admin Console (/admin):**
  * Store analytics dashboard (total games, approved count, licenses sold, total revenue, and studio revenue share).
  * Full CRUD operations for games with dynamic platform-specific form fields.
  * Moderation toggle (APPROVED ↔ PENDING) and publisher registration.
* **REST API (/api/games):**
  * Full JSON CRUD endpoints tested via test-games.http, backed by centralized @ControllerAdvice exception handling.

---

## 🚀 How to Run Locally

1. Clone the repository:
   `bash
   git clone [https://github.com/Fait23/SteamLite_01.git](https://github.com/Fait23/SteamLite_01.git)
   cd SteamLite_01
   

## Run with Docker Compose

Docker Compose starts the application and PostgreSQL 16 with a persistent named database volume. The default credentials are for local development only; set your own values in a local `.env` file before deployment. To create one from the example in PowerShell, run `Copy-Item .env.example .env` and edit `.env`.

```powershell
docker compose build
docker compose up -d
docker compose logs -f app
docker compose down
```

Use `docker compose logs -f db` to follow PostgreSQL logs. Stopping with `docker compose down` keeps the `postgres_data` volume; `docker compose down -v` also deletes the database data. Local development and tests can continue to use `.\mvnw.cmd test`; tests use the isolated H2 configuration.
Changing `DB_USERNAME` or `DB_PASSWORD` later does not update credentials already initialized in the persistent PostgreSQL volume.
After startup, open the storefront at `http://localhost:8080`.
Run `docker compose ps` to check the application and database service status.
   
