package com.example.demo.repository;

import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.WalletTransaction;
import com.example.demo.model.TransactionHistoryEntry;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcStoreRepository implements StoreRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcStoreRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Publisher> findAllPublishers() {
        return jdbcTemplate.query("SELECT * FROM publishers ORDER BY name",
                new BeanPropertyRowMapper<>(Publisher.class));
    }

    @Override
    public void savePublisher(Publisher publisher) {
        jdbcTemplate.update("INSERT INTO publishers (name, country, founded_year) VALUES (?, ?, ?)",
                publisher.getName(), publisher.getCountry(), publisher.getFoundedYear());
    }


    @Override
    public Optional<User> findUserById(int id) {
        try {
            User user = jdbcTemplate.queryForObject("SELECT * FROM users WHERE id = ?",
                    new BeanPropertyRowMapper<>(User.class), id);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean debitUserBalance(int userId, BigDecimal amount) {
        return jdbcTemplate.update("UPDATE users SET balance = balance - ? WHERE id = ? AND balance >= ?",
                amount, userId, amount) == 1;
    }

    @Override
    public void creditWalletBalance(int userId, BigDecimal amount) {
        jdbcTemplate.update("UPDATE users SET balance = balance + ? WHERE id = ?", amount, userId);
    }

    @Override
    public boolean hasRedeemedPromo(int userId, String promoCode) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_transactions WHERE user_id = ? AND promo_code = ?",
                Integer.class, userId, promoCode);
        return count != null && count > 0;
    }

    @Override
    public void saveWalletTransaction(int userId, BigDecimal amount, BigDecimal bonus,
                                      String paymentMethod, String cardLastFour, String promoCode) {
        jdbcTemplate.update("""
                        INSERT INTO wallet_transactions (user_id, amount, bonus, payment_method, card_last_four, promo_code)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """,
                userId, amount, bonus, paymentMethod, cardLastFour, promoCode);
    }

    @Override
    public List<WalletTransaction> findWalletTransactions(int userId) {
        return jdbcTemplate.query("SELECT * FROM wallet_transactions WHERE user_id = ? ORDER BY created_at DESC",
                new BeanPropertyRowMapper<>(WalletTransaction.class), userId);
    }

    @Override
    public List<TransactionHistoryEntry> findTransactionHistory(int userId) {
        String sql = """
                SELECT created_at, type, description, amount
                FROM (
                    SELECT wt.created_at, 'TOP_UP' AS type,
                           CASE WHEN wt.payment_method = 'PROMO'
                                THEN 'Пополнение кошелька · промокод ' || wt.promo_code
                                ELSE 'Пополнение кошелька · карта •••• ' || COALESCE(wt.card_last_four, '')
                           END AS description,
                           wt.amount + wt.bonus AS amount
                    FROM wallet_transactions wt
                    WHERE wt.user_id = ?
                    UNION ALL
                    SELECT pt.created_at, 'PURCHASE' AS type, pt.game_title AS description,
                           -pt.amount AS amount
                    FROM purchase_transactions pt
                    WHERE pt.user_id = ?
                    UNION ALL
                    SELECT ul.purchased_at AS created_at, 'PURCHASE' AS type, g.title AS description,
                           CAST(-ul.purchase_price AS DECIMAL(12, 2)) AS amount
                    FROM user_library ul
                    JOIN games g ON g.id = ul.game_id
                    WHERE ul.user_id = ?
                      AND NOT EXISTS (
                          SELECT 1 FROM purchase_transactions pt
                          WHERE pt.user_id = ul.user_id AND pt.game_id = ul.game_id
                      )
                ) history
                ORDER BY created_at DESC, type ASC
                """;
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TransactionHistoryEntry.class),
                userId, userId, userId);
    }

    @Override
    public boolean isGameOwned(int userId, int gameId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_library WHERE user_id = ? AND game_id = ?",
                Integer.class, userId, gameId);
        return count != null && count > 0;
    }

    @Override
    public void addToLibrary(int userId, int gameId, double purchasePrice) {
        jdbcTemplate.update(
                "INSERT INTO user_library (user_id, game_id, purchase_price) VALUES (?, ?, ?)",
                userId, gameId, purchasePrice);
    }

    @Override
    public void recordGamePurchase(int userId, int gameId, String gameTitle, BigDecimal amount) {
        jdbcTemplate.update("""
                        INSERT INTO purchase_transactions (user_id, game_id, game_title, amount)
                        VALUES (?, ?, ?, ?)
                        """,
                userId, gameId, gameTitle, amount);
    }

    @Override
    public List<Game> findLibraryGames(int userId) {
        String sql = "SELECT g.*, p.name AS publisher_name " +
                "FROM user_library ul " +
                "JOIN games g ON ul.game_id = g.id " +
                "JOIN publishers p ON g.publisher_id = p.id " +
                "WHERE ul.user_id = ? ORDER BY ul.purchased_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Game.class), userId);
    }

    @Override
    public double calculateTotalStoreRevenue() {
        Double sum = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(purchase_price), 0) FROM user_library", Double.class);
        return sum != null ? Math.round(sum * 100.0) / 100.0 : 0.0;
    }

    @Override
    public int countTotalPurchases() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user_library", Integer.class);
        return count != null ? count : 0;
    }
    @Override
    public boolean isInWishlist(int userId, int gameId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wishlist WHERE user_id = ? AND game_id = ?",
                Integer.class, userId, gameId);
        return count != null && count > 0;
    }

    @Override
    public void toggleWishlist(int userId, int gameId) {
        if (isInWishlist(userId, gameId)) {
            jdbcTemplate.update("DELETE FROM wishlist WHERE user_id = ? AND game_id = ?", userId, gameId);
        } else {
            jdbcTemplate.update("INSERT INTO wishlist (user_id, game_id) VALUES (?, ?)", userId, gameId);
        }
    }

    @Override
    public List<Game> findWishlistGames(int userId) {
        String sql = "SELECT g.*, p.name AS publisher_name " +
                "FROM wishlist w " +
                "JOIN games g ON w.game_id = g.id " +
                "JOIN publishers p ON g.publisher_id = p.id " +
                "WHERE w.user_id = ? ORDER BY w.added_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Game.class), userId);
    }

    @Override
    public void removeFromWishlist(int userId, int gameId) {
        jdbcTemplate.update("DELETE FROM wishlist WHERE user_id = ? AND game_id = ?", userId, gameId);
    }

    @Override
    public List<Review> findReviewsByGameId(int gameId) {
        String sql = "SELECT r.*, u.username FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.game_id = ? ORDER BY r.created_at DESC, r.id DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), gameId);
    }

    @Override
    public void saveReview(Review review) {
        jdbcTemplate.update(
                "INSERT INTO reviews (game_id, user_id, score, comment) VALUES (?, ?, ?, ?)",
                review.getGameId(), review.getUserId(), review.getScore(), review.getComment());
    }

    @Override
    public boolean deleteReview(int reviewId, int gameId, int userId, boolean admin) {
        int deleted = admin
                ? jdbcTemplate.update("DELETE FROM reviews WHERE id = ? AND game_id = ?", reviewId, gameId)
                : jdbcTemplate.update("DELETE FROM reviews WHERE id = ? AND game_id = ? AND user_id = ?",
                        reviewId, gameId, userId);
        return deleted == 1;
    }

    @Override
    public Double calculateAverageScore(int gameId) {
        return jdbcTemplate.queryForObject(
                "SELECT ROUND(AVG(score), 1) FROM reviews WHERE game_id = ?",
                Double.class, gameId);
    }
}