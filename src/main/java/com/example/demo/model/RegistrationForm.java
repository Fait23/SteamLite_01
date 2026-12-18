package com.example.demo.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationForm {
    @NotBlank(message = "Укажите имя пользователя")
    @Size(min = 3, max = 50, message = "Имя пользователя должно содержать от 3 до 50 символов")
    private String username;

    @NotBlank(message = "Укажите email")
    @Email(message = "Введите корректный email")
    @Size(max = 100, message = "Email слишком длинный")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 72, message = "Пароль должен содержать от 6 до 72 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    @Size(min = 6, max = 72, message = "Пароль должен содержать от 6 до 72 символов")
    private String confirmPassword;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}