package com.example.demo.repository;

import com.example.demo.model.Game;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcGameRepository implements GameRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcGameRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String FIND_ALL_SQL = """
            SELECT g.*, g.screenshot_1 AS screenshot1, g.screenshot_2 AS screenshot2, p.name AS publisher_name
            FROM games g JOIN publishers p ON g.publisher_id = p.id
            ORDER BY g.id
            """;

    private static final String APPROVED_FILTER_SQL = """
            WHERE g.status = 'APPROVED'
              AND (? = 'ALL' OR UPPER(g.platform) = UPPER(?))
              AND (? = '' OR LOWER(g.title) LIKE LOWER(?) OR LOWER(g.category) LIKE LOWER(?)
                   OR LOWER(p.name) LIKE LOWER(?))
              AND (? = '' OR LOWER(g.category) = LOWER(?))
              AND (? = FALSE OR g.price = 0)
              AND (? = FALSE OR g.discount_percent > 0)
            """;

    private static final String APPROVED_SORT_FEATURED = "g.rating DESC, g.id ASC";
    private static final String APPROVED_SORT_PRICE_ASC =
            "CASE WHEN g.price = 0 THEN 0 ELSE ROUND(CAST(g.price * (100 - g.discount_percent) / 100.0 AS DECIMAL(12, 2)), 2) END ASC, g.id ASC";
    private static final String APPROVED_SORT_PRICE_DESC =
            "CASE WHEN g.price = 0 THEN 0 ELSE ROUND(CAST(g.price * (100 - g.discount_percent) / 100.0 AS DECIMAL(12, 2)), 2) END DESC, g.id ASC";
    private static final String APPROVED_SORT_RATING = "g.rating DESC, g.id ASC";
    private static final String APPROVED_SORT_NEWEST = "g.release_year DESC NULLS LAST, g.id ASC";

    private static final String COUNT_APPROVED_SQL = """
            SELECT COUNT(*) FROM games g JOIN publishers p ON g.publisher_id = p.id
            """ + APPROVED_FILTER_SQL;

    private static final String FIND_APPROVED_GENRES_SQL = """
            SELECT DISTINCT g.category FROM games g
            WHERE g.status = 'APPROVED' AND g.category IS NOT NULL AND TRIM(g.category) <> ''
            ORDER BY g.category
            """;

    private static final String FIND_TOP_DISCOUNTED_APPROVED_SQL = """
            SELECT g.*, g.screenshot_1 AS screenshot1, g.screenshot_2 AS screenshot2,
                   p.name AS publisher_name
            FROM games g JOIN publishers p ON g.publisher_id = p.id
            WHERE g.status = 'APPROVED' AND g.price > 0 AND g.discount_percent > 0
            ORDER BY g.discount_percent DESC, g.rating DESC, g.id ASC
            LIMIT ?
            """;

    private static final String FIND_BY_ID_SQL = """
            SELECT g.*, g.screenshot_1 AS screenshot1, g.screenshot_2 AS screenshot2, p.name AS publisher_name
            FROM games g JOIN publishers p ON g.publisher_id = p.id
            WHERE g.id = ?
            """;

    private static final String INSERT_GAME_SQL = """
            INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status,
                release_year, description, cover_url, screenshot_1, screenshot_2,
                ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_GAME_SQL = """
            UPDATE games SET publisher_id = ?, platform = ?, title = ?, price = ?, discount_percent = ?, rating = ?,
                category = ?, status = ?, release_year = ?, description = ?, cover_url = ?, screenshot_1 = ?, screenshot_2 = ?,
                ram_gb = ?, storage_gb = ?, console_type = ?, is_physical_disc = ?, has_iap = ?, download_size_mb = ?
            WHERE id = ?
            """;

    @Override
    public List<Game> findAll() {
        return jdbcTemplate.query(FIND_ALL_SQL,
                new BeanPropertyRowMapper<>(Game.class));
    }

    @Override
    public List<Game> findApprovedByFilter(String platform, String search, String genre, boolean freeOnly,
                                           boolean discountedOnly, String sort, int limit, int offset) {
        String platformFilter = platform == null || platform.isBlank() ? "ALL" : platform.trim();
        String searchFilter = search == null ? "" : search.trim();
        String genreFilter = genre == null ? "" : genre.trim();
        String searchPattern = "%" + searchFilter + "%";
        String query = """
                SELECT g.*, g.screenshot_1 AS screenshot1, g.screenshot_2 AS screenshot2, p.name AS publisher_name
                FROM games g JOIN publishers p ON g.publisher_id = p.id
                """ + APPROVED_FILTER_SQL + " ORDER BY " + approvedSortOrder(sort) + " LIMIT ? OFFSET ?";
        return jdbcTemplate.query(query, new BeanPropertyRowMapper<>(Game.class),
                platformFilter, platformFilter, searchFilter, searchPattern, searchPattern, searchPattern,
                genreFilter, genreFilter, freeOnly, discountedOnly, limit, offset);
    }

    @Override
    public int countApprovedByFilter(String platform, String search, String genre, boolean freeOnly,
                                     boolean discountedOnly) {
        String platformFilter = platform == null || platform.isBlank() ? "ALL" : platform.trim();
        String searchFilter = search == null ? "" : search.trim();
        String genreFilter = genre == null ? "" : genre.trim();
        String searchPattern = "%" + searchFilter + "%";
        Integer count = jdbcTemplate.queryForObject(COUNT_APPROVED_SQL, Integer.class,
                platformFilter, platformFilter, searchFilter, searchPattern, searchPattern, searchPattern,
                genreFilter, genreFilter, freeOnly, discountedOnly);
        return count == null ? 0 : count;
    }

    @Override
    public List<String> findApprovedGenres() {
        return jdbcTemplate.queryForList(FIND_APPROVED_GENRES_SQL, String.class);
    }

    @Override
    public List<Game> findTopDiscountedApproved(int limit) {
        return jdbcTemplate.query(FIND_TOP_DISCOUNTED_APPROVED_SQL,
                new BeanPropertyRowMapper<>(Game.class), limit);
    }

    @Override
    public List<Game> findSimilarApprovedByGenre(String genre, int excludedGameId, int limit) {
        String sql = """
                SELECT g.*, g.screenshot_1 AS screenshot1, g.screenshot_2 AS screenshot2,
                       p.name AS publisher_name
                FROM games g JOIN publishers p ON g.publisher_id = p.id
                WHERE g.status = 'APPROVED' AND LOWER(g.category) = LOWER(?) AND g.id <> ?
                ORDER BY g.rating DESC, g.id ASC
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Game.class), genre, excludedGameId, limit);
    }

    private String approvedSortOrder(String sort) {
        if (sort == null) {
            return APPROVED_SORT_FEATURED;
        }
        return switch (sort) {
            case "price-asc" -> APPROVED_SORT_PRICE_ASC;
            case "price-desc" -> APPROVED_SORT_PRICE_DESC;
            case "rating-desc" -> APPROVED_SORT_RATING;
            case "newest" -> APPROVED_SORT_NEWEST;
            default -> APPROVED_SORT_FEATURED;
        };
    }

    @Override
    public Optional<Game> findById(int id) {
        try {
            Game game = jdbcTemplate.queryForObject(
                    FIND_BY_ID_SQL,
                    new BeanPropertyRowMapper<>(Game.class), id);
            return Optional.ofNullable(game);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public void save(Game game) {
        jdbcTemplate.update(INSERT_GAME_SQL,
                game.getPublisherId(), game.getPlatform(), game.getTitle(), game.getPrice(),
                game.getDiscountPercent(), game.getRating(), game.getCategory(), game.getStatus(),
                game.getReleaseYear() != null ? game.getReleaseYear() : 2025,
                game.getDescription(), game.getCoverUrl(), game.getScreenshot1(), game.getScreenshot2(),
                game.getRamGb(), game.getStorageGb(), game.getConsoleType(),
                game.getIsPhysicalDisc(), game.getHasIap(), game.getDownloadSizeMb());
    }

    @Override
    public boolean update(int id, Game game) {
        int rows = jdbcTemplate.update(UPDATE_GAME_SQL, game.getPublisherId(), game.getPlatform(), game.getTitle(), game.getPrice(),
                game.getDiscountPercent(), game.getRating(), game.getCategory(), game.getStatus(),
                game.getReleaseYear() != null ? game.getReleaseYear() : 2025,
                game.getDescription(), game.getCoverUrl(), game.getScreenshot1(), game.getScreenshot2(),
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