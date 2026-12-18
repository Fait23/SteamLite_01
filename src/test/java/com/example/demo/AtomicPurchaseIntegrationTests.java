package com.example.demo;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.service.StoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AtomicPurchaseIntegrationTests {

    private static final String PLACEHOLDER_PASSWORD_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StoreService storeService;

    @Test
    void simultaneousPurchasesCannotOverspendOrCreateDuplicateLibraryEntries() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "purchase_test_" + suffix;
        String email = suffix + "@purchase-test.example";
        jdbcTemplate.update("""
                        INSERT INTO users (username, email, password_hash, balance, role)
                        VALUES (?, ?, ?, 30.00, 'USER')
                        """,
                username, email, PLACEHOLDER_PASSWORD_HASH);
        int userId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Integer.class, email);
        int gameId = jdbcTemplate.queryForObject(
                "SELECT id FROM games WHERE title = ?", Integer.class, "Cyberpunk 2077");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Boolean>> purchases = new ArrayList<>();
            for (int attempt = 0; attempt < 2; attempt++) {
                purchases.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(10, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Concurrent purchase barrier timed out");
                    }
                    try {
                        storeService.purchaseGame(userId, gameId);
                        return true;
                    } catch (BusinessRuleException exception) {
                        return false;
                    }
                }));
            }

            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<Boolean> results = List.of(
                    purchases.get(0).get(15, TimeUnit.SECONDS),
                    purchases.get(1).get(15, TimeUnit.SECONDS));

            assertThat(results.stream().filter(Boolean::booleanValue).count()).isEqualTo(1);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT balance FROM users WHERE id = ?", Double.class, userId)).isZero();
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM user_library WHERE user_id = ? AND game_id = ?",
                    Integer.class, userId, gameId)).isEqualTo(1);
            assertThat(jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM purchase_transactions WHERE user_id = ? AND game_id = ?",
                    Integer.class, userId, gameId)).isEqualTo(1);
        } finally {
            start.countDown();
            executor.shutdownNow();
            jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);
        }
    }
}