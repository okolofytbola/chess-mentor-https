package com.example.demo.api;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.model.UserModel;
import com.example.demo.model.roleEnum;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtils;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Tag(name = "Авторизация", description = "Вход и регистрация. Тестовые аккаунты: admin / admin123 (ADMIN), " +
        "teacher1 / teacher123 (TEACHER), user1 / user1234 (USER)")
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Operation(
            summary = "Войти и получить JWT-токен",
            description = "Передайте логин и пароль. Полученный токен вставьте в кнопку Authorize в Swagger UI " +
                    "(достаточно самого токена, слово Bearer добавится автоматически).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Токен выдан",
                            content = @Content(schema = @Schema(implementation = LoginResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "401", description = "Неверный логин или пароль")
            }
    )
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            String token = jwtUtils.generateToken(auth.getName());
            return ResponseEntity.ok(new LoginResponse(token, auth.getName()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Неверный логин или пароль"));
        }
    }

    @Operation(
            summary = "Зарегистрироваться",
            description = "Создаёт пользователя с ролью USER. Пароль хранится в виде BCrypt-хэша.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Пользователь создан"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации или логин/email заняты")
            }
    )
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        Map<String, String> errors = new HashMap<>();
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            errors.put("username", "Пользователь с таким логином уже существует");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            errors.put("email", "Пользователь с таким email уже существует");
        }
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        UserModel user = new UserModel();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRegistrationDate(LocalDate.now());
        user.setRating(0);
        user.setActive(true);
        user.setRoles(Set.of(roleEnum.USER));
        userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Регистрация выполнена"));
    }
}
