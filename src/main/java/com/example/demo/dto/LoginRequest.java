package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Данные для входа в систему")
public class LoginRequest {
    @Schema(description = "Имя пользователя", example = "admin")
    @NotBlank(message = "Логин обязателен")
    private String username;

    @Schema(description = "Пароль", example = "admin123")
    @NotBlank(message = "Пароль обязателен")
    private String password;

    public LoginRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
