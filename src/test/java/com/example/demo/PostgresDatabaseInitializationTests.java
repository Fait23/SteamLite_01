package com.example.demo;

import com.example.demo.repository.JdbcStoreRepository;
import com.example.demo.service.SeedAccountInitializer;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PostgresDatabaseInitializationTests {

    private static final String PLACEHOLDER_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Test
    void postgresModeSchemaAndSeedsAreRepeatableAndUseNaturalKeys() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:postgres-mode-" + UUID.randomUUID()
                + ";DB_CLOSE_DELAY=-1;MODE=PostgreSQL");
        dataSource.setUser("sa");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        try {
            runSchema(dataSource);
            assertThat(count(jdbcTemplate, "purchase_transactions")).isZero();
            jdbcTemplate.update("INSERT INTO publishers (id, name, country, founded_year) VALUES (?, ?, ?, ?)",
                    900, "CD Projekt Red", "Poland", 2002);
            jdbcTemplate.update("""
                            INSERT INTO games (id, publisher_id, platform, title, price, discount_percent, rating, status, cover_url)
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """,
                    901, 900, "PC", "Cyberpunk 2077", 59.99, 50, 9.1, "APPROVED",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg");
            jdbcTemplate.update("""
                            INSERT INTO users (id, username, email, password_hash, balance, role)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """,
                    902, "daniar_dev", "daniar@alatoo.edu.kg", PLACEHOLDER_PASSWORD_HASH, 123.45, "USER");

            runData(dataSource);

            assertCatalog(jdbcTemplate);
            assertThat(count(jdbcTemplate, "users")).isEqualTo(5);
            assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews r JOIN users u ON u.id = r.user_id "
                    + "WHERE u.email IN ('anna.review@steamlite.invalid', 'oleg.review@steamlite.invalid')",
                    Integer.class)).isEqualTo(30);
            assertThat(jdbcTemplate.queryForObject("SELECT COUNT(DISTINCT r.game_id) FROM reviews r "
                    + "JOIN users u ON u.id = r.user_id "
                    + "WHERE u.email IN ('anna.review@steamlite.invalid', 'oleg.review@steamlite.invalid')",
                    Integer.class)).isEqualTo(15);
            assertThat(jdbcTemplate.queryForObject("SELECT MIN(score) FROM reviews r JOIN users u ON u.id = r.user_id "
                    + "WHERE u.email IN ('anna.review@steamlite.invalid', 'oleg.review@steamlite.invalid')",
                    Integer.class)).isEqualTo(6);
            assertThat(jdbcTemplate.queryForObject("SELECT MAX(score) FROM reviews r JOIN users u ON u.id = r.user_id "
                    + "WHERE u.email IN ('anna.review@steamlite.invalid', 'oleg.review@steamlite.invalid')",
                    Integer.class)).isEqualTo(10);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT publisher_id FROM games WHERE title = ?", Integer.class, "Cyberpunk 2077"))
                    .isEqualTo(900);

            int accountId = jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE email = ?", Integer.class, "daniar@alatoo.edu.kg");
            int witcherId = jdbcTemplate.queryForObject(
                    "SELECT id FROM games WHERE title = ?", Integer.class, "The Witcher 3: Wild Hunt");
            int dotaId = jdbcTemplate.queryForObject(
                    "SELECT id FROM games WHERE title = ?", Integer.class, "Dota 2");
            int eldenRingId = jdbcTemplate.queryForObject(
                    "SELECT id FROM games WHERE title = ?", Integer.class, "Elden Ring");

            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            SeedAccountInitializer accountInitializer = new SeedAccountInitializer(jdbcTemplate, passwordEncoder);
            accountInitializer.run(new DefaultApplicationArguments(new String[0]));
            String upgradedPasswordHash = jdbcTemplate.queryForObject(
                    "SELECT password_hash FROM users WHERE id = ?", String.class, accountId);
            assertThat(passwordEncoder.matches("User123!", upgradedPasswordHash)).isTrue();

            jdbcTemplate.update("UPDATE users SET balance = ? WHERE id = ?", 12.34, accountId);
            jdbcTemplate.update("UPDATE games SET price = ? WHERE title = ?", 77.77, "Cyberpunk 2077");
            jdbcTemplate.update("UPDATE reviews SET score = ? WHERE game_id = ? AND user_id = ?",
                    8, witcherId, accountId);
            String existingPasswordHash = passwordEncoder.encode("Changed123!");
            jdbcTemplate.update("UPDATE users SET password_hash = ?, role = 'ADMIN' WHERE id = ?",
                    existingPasswordHash, accountId);
            jdbcTemplate.update("DELETE FROM user_library WHERE user_id = ? AND game_id = ?", accountId, dotaId);
            jdbcTemplate.update("DELETE FROM wishlist WHERE user_id = ? AND game_id = ?", accountId, eldenRingId);

            int annaId = jdbcTemplate.queryForObject(
                    "SELECT id FROM users WHERE email = ?", Integer.class, "anna.review@steamlite.invalid");
            int cyberpunkId = jdbcTemplate.queryForObject(
                    "SELECT id FROM games WHERE title = ?", Integer.class, "Cyberpunk 2077");
            jdbcTemplate.update("DELETE FROM reviews WHERE game_id = ? AND user_id = ?", cyberpunkId, annaId);

            runSchema(dataSource);
            runData(dataSource);
            accountInitializer.run(new DefaultApplicationArguments(new String[0]));

            assertCatalog(jdbcTemplate);
            assertThat(count(jdbcTemplate, "users")).isEqualTo(5);
            assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews r JOIN users u ON u.id = r.user_id "
                    + "WHERE u.email IN ('anna.review@steamlite.invalid', 'oleg.review@steamlite.invalid')",
                    Integer.class)).isEqualTo(29);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT balance FROM users WHERE id = ?", Double.class, accountId)).isEqualTo(12.34);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT price FROM games WHERE title = ?", Double.class, "Cyberpunk 2077")).isEqualTo(77.77);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT password_hash FROM users WHERE id = ?", String.class, accountId))
                    .isEqualTo(existingPasswordHash);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT role FROM users WHERE id = ?", String.class, accountId)).isEqualTo("ADMIN");
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM user_library WHERE user_id = ? AND game_id = ?",
                    Integer.class, accountId, dotaId)).isZero();
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM wishlist WHERE user_id = ? AND game_id = ?",
                    Integer.class, accountId, eldenRingId)).isZero();
            assertThat(new JdbcStoreRepository(jdbcTemplate).calculateAverageScore(witcherId)).isEqualTo(8.7);

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO publishers (name, country, founded_year) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, "Generated-key test publisher");
                statement.setString(2, "Test");
                statement.setInt(3, 2026);
                return statement;
            }, keyHolder);
            assertThat(keyHolder.getKey()).isNotNull();
            assertThat(keyHolder.getKey().longValue()).isPositive();
        } finally {
            jdbcTemplate.execute("SHUTDOWN");
        }
    }

    private void runSchema(JdbcDataSource dataSource) {
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
    }

    private void runData(JdbcDataSource dataSource) {
        new ResourceDatabasePopulator(new ClassPathResource("data.sql")).execute(dataSource);
    }

    private int count(JdbcTemplate jdbcTemplate, String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private void assertCatalog(JdbcTemplate jdbcTemplate) {
        assertThat(count(jdbcTemplate, "publishers")).isEqualTo(25);
        assertThat(count(jdbcTemplate, "games")).isEqualTo(42);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM games WHERE status = 'APPROVED'", Integer.class)).isEqualTo(40);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT title) FROM games", Integer.class)).isEqualTo(42);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT category) FROM games WHERE category IN "
                        + "('Action', 'RPG', 'Strategy', 'Indie', 'Shooter', 'Adventure', 'Simulation', 'Horror', 'Racing', 'Puzzle')",
                Integer.class)).isEqualTo(10);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM games WHERE cover_url LIKE ?", Integer.class,
                "https://cdn.cloudflare.steamstatic.com/steam/apps/%/header.jpg")).isEqualTo(39);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM games WHERE cover_url = ?", Integer.class,
                "/images/screenshot-placeholder.svg")).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT cover_url FROM games WHERE title = ?", String.class, "Baldur's Gate 3"))
                .isEqualTo("https://cdn.cloudflare.steamstatic.com/steam/apps/1086940/header.jpg");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT price FROM games WHERE title = ?", Double.class, "The Sims 4")).isZero();
    }
}