package com.example.demo.repository;

import com.example.demo.model.AccountPrincipal;
import com.example.demo.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JdbcAccountRepository implements AccountRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<AccountPrincipal> findByEmail(String email) {
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(
                    "SELECT * FROM users WHERE LOWER(email) = LOWER(?)",
                    (resultSet, rowNumber) -> {
                        User user = new User();
                        user.setId(resultSet.getInt("id"));
                        user.setUsername(resultSet.getString("username"));
                        user.setEmail(resultSet.getString("email"));
                        user.setBalance(resultSet.getDouble("balance"));
                        user.setRole(resultSet.getString("role"));
                        return new AccountPrincipal(user, resultSet.getString("password_hash"));
                    }, email));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByUsernameOrEmail(String username, String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)",
                Integer.class, username, email);
        return count != null && count > 0;
    }

    @Override
    public void save(User user, String passwordHash) {
        jdbcTemplate.update("INSERT INTO users (username, email, password_hash, balance, role) VALUES (?, ?, ?, 0, 'USER')",
                user.getUsername(), user.getEmail(), passwordHash);
    }
}