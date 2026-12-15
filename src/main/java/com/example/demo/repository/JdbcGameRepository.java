package com.example.demo.repository;

import com.example.demo.model.Game;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcGameRepository implements GameRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcGameRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String BASE_SELECT =
            "SELECT g.*, p.name AS publisher_name " +
                    "FROM games g JOIN publishers p ON g.publisher_id = p.id ";

    @Override
    public List<Game> findAll() {
        return jdbcTemplate.query(BASE_SELECT + "ORDER BY g.id",
                new BeanPropertyRowMapper<>(Game.class));
    }

    @Override
    public List<Game> findApprovedByFilter(String platform, String search) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE g.status = 'APPROVED' ");
        List<Object> params = new ArrayList<>();

        if (platform != null && !platform.isBlank() && !"ALL".equalsIgnoreCase(platform)) {
            sql.append("AND UPPER(g.platform) = UPPER(?) ");
            params.add(platform.trim());
        }
        if (search != null && !search.isBlank()) {
            sql.append("AND (LOWER(g.title) LIKE LOWER(?) OR LOWER(g.category) LIKE LOWER(?)) ");
            String pattern = "%" + search.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        sql.append("ORDER BY g.rating DESC, g.id ASC");

        return jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(Game.class), params.toArray());
    }

    @Override
    public Optional<Game> findById(int id) {
        try {
            Game game = jdbcTemplate.queryForObject(
                    BASE_SELECT + "WHERE g.id = ?",
                    new BeanPropertyRowMapper<>(Game.class), id);
            return Optional.ofNullable(game);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(Game game) {
        String sql = "INSERT INTO games (publisher_id, platform, title, price, rating, category, status, " +
                "ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                game.getPublisherId(), game.getPlatform(), game.getTitle(), game.getPrice(),
                game.getRating(), game.getCategory(), game.getStatus(),
                game.getRamGb(), game.getStorageGb(), game.getConsoleType(),
                game.getIsPhysicalDisc(), game.getHasIap(), game.getDownloadSizeMb());
    }

    @Override
    public boolean update(int id, Game game) {
        String sql = "UPDATE games SET publisher_id = ?, platform = ?, title = ?, price = ?, rating = ?, " +
                "category = ?, status = ?, ram_gb = ?, storage_gb = ?, console_type = ?, " +
                "is_physical_disc = ?, has_iap = ?, download_size_mb = ? WHERE id = ?";
        int rows = jdbcTemplate.update(sql,
                game.getPublisherId(), game.getPlatform(), game.getTitle(), game.getPrice(),
                game.getRating(), game.getCategory(), game.getStatus(),
                game.getRamGb(), game.getStorageGb(), game.getConsoleType(),
                game.getIsPhysicalDisc(), game.getHasIap(), game.getDownloadSizeMb(), id);
        return rows > 0;
    }

    @Override
    public boolean deleteById(int id) {
        return jdbcTemplate.update("DELETE FROM games WHERE id = ?", id) > 0;
    }

    @Override
    public void updateRating(int gameId, double newRating) {
        jdbcTemplate.update("UPDATE games SET rating = ? WHERE id = ?", newRating, gameId);
    }
}