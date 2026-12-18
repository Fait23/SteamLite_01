package com.example.demo.service;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.model.AccountPrincipal;
import com.example.demo.model.RegistrationForm;
import com.example.demo.model.User;
import com.example.demo.repository.AccountRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AccountService implements UserDetailsService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AccountPrincipal loadUserByUsername(String email) throws UsernameNotFoundException {
        return accountRepository.findByEmail(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Аккаунт с таким email не найден"));
    }

    @Transactional
    public void register(RegistrationForm form) {
        String username = form.getUsername().trim().toLowerCase(Locale.ROOT);
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessRuleException("Пароли не совпадают");
        }
        if (accountRepository.existsByUsernameOrEmail(username, email)) {
            throw new BusinessRuleException("Имя пользователя или email уже зарегистрированы");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole("USER");
        try {
            accountRepository.save(user, passwordEncoder.encode(form.getPassword()));
        } catch (DuplicateKeyException exception) {
            throw new BusinessRuleException("Имя пользователя или email уже зарегистрированы");
        }
    }
}