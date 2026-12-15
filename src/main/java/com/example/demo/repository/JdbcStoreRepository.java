package com.example.demo.repository;

import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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
    public List<User> findAllUsers() {
        return jdbcTemplate.query("SELECT * FROM users ORDER BY id",
                new BeanPropertyRowMapper<>(User.class));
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
    public void updateUserBalance(int userId, double newBalance) {
        jdbcTemplate.update("UPDATE users SET balance = ? WHERE id = ?", newBalance, userId);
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
    public List<Review> findReviewsByGameId(int gameId) {
        String sql = "SELECT r.*, u.username FROM reviews r " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.game_id = ? ORDER BY r.created_at DESC";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Review.class), gameId);
    }@Override
    public void saveReview(Review review) {
        jdbcTemplate.update(
                "INSERT INTO reviews (game_id, user_id, score, comment) VALUES (?, ?, ?, ?)",
                review.getGameId(), review.getUserId(), review.getScore(), review.getComment());
    }

    @Override
    public Double calculateAverageScore(int gameId) {
        return jdbcTemplate.queryForObject(
                "SELECT ROUND(AVG(CAST(score AS DOUBLE)), 1) FROM reviews WHERE game_id = ?",
                Double.class, gameId);
    }
}