package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для регистрации нового пользователя")
public class RegisterRequest {

    @Schema(description = "Логин (от 4 до 30 символов)", example = "newplayer")
    @NotBlank(message = "Имя обязательно")
    @Size(min = 4, max = 30, message = "От 4 до 30 символов")
    private String username;

    @Schema(description = "Email", example = "player@chess.com")
    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный email")
    @Size(max = 50, message = "Максимум 50 символов")
    private String email;

    @Schema(description = "Пароль (от 8 до 50 символов)", example = "password123")
    @NotBlank(message = "Пароль обязателен")
    @Size(min = 8, max = 50, message = "От 8 до 50 символов")
    private String password;

    public RegisterRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
