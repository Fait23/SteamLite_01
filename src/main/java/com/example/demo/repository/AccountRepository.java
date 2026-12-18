package com.example.demo.repository;

import com.example.demo.model.AccountPrincipal;
import com.example.demo.model.User;

import java.util.Optional;

public interface AccountRepository {
    Optional<AccountPrincipal> findByEmail(String email);
    boolean existsByUsernameOrEmail(String username, String email);
    void save(User user, String passwordHash);
}