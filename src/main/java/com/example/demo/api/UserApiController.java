package com.example.demo.api;

import com.example.demo.model.UserModel;
import com.example.demo.model.roleEnum;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PracticeService;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Tag(name = "Пользователи", description = "Управление пользователями и их ролями. Доступно только роли ADMIN " +
        "(кроме списка авторов уроков).")
@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
public class UserApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PracticeService practiceService;

    @Schema(description = "Тело запроса для создания пользователя")
    public static class UserCreateRequest {
        @Schema(description = "Логин", example = "player01")
        @NotBlank(message = "Имя обязательно")
        @Size(min = 4, max = 30, message = "От 4 до 30 символов")
        public String username;

        @Schema(description = "Email", example = "player01@chess.com")
        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный email")
        @Size(max = 50, message = "Максимум 50 символов")
        public String email;

        @Schema(description = "Пароль", example = "password123")
        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 50, message = "От 8 до 50 символов")
        public String password;

        @Schema(description = "Роли: USER, TEACHER, ADMIN", example = "[\"USER\"]")
        @NotEmpty(message = "Укажите хотя бы одну роль")
        public List<String> roles;
    }

    @Schema(description = "Тело запроса для изменения пользователя")
    public static class UserUpdateRequest {
        @Schema(description = "Логин", example = "player01")
        @NotBlank(message = "Имя обязательно")
        @Size(min = 4, max = 30, message = "От 4 до 30 символов")
        public String username;

        @Schema(description = "Email", example = "player01@chess.com")
        @NotBlank(message = "Email обязателен")
        @Email(message = "Некорректный email")
        @Size(max = 50, message = "Максимум 50 символов")
        public String email;

        @Schema(description = "Рейтинг", example = "800")
        @PositiveOrZero(message = "Рейтинг >= 0")
        public Integer rating;

        @Schema(description = "Аккаунт активен", example = "true")
        public Boolean active;
    }

    @Schema(description = "Тело запроса для смены ролей")
    public static class RolesRequest {
        @Schema(description = "Роли: USER, TEACHER, ADMIN", example = "[\"USER\", \"TEACHER\"]")
        @NotEmpty(message = "Укажите хотя бы одну роль")
        public List<String> roles;
    }

    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список пользователей. Можно фильтровать по части логина.",
            parameters = @Parameter(name = "username", description = "Фильтр по логину", example = "user"),
            responses = @ApiResponse(responseCode = "200", description = "Список пользователей",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<UserModel>> getAll(@RequestParam(required = false) String username) {
        if (username != null && !username.isBlank()) {
            return ResponseEntity.ok(userService.findByUsername(username));
        }
        return ResponseEntity.ok(userService.findAll());
    }

    @Operation(
            summary = "Получить авторов уроков",
            description = "Список пользователей с ролью TEACHER или ADMIN (id и логин) для выбора автора урока.",
            responses = @ApiResponse(responseCode = "200", description = "Список авторов")
    )
    @GetMapping("/authors")
    public ResponseEntity<List<Map<String, Object>>> authors() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserModel user : userService.findAll()) {
            if (user.getRoles().contains(roleEnum.TEACHER) || user.getRoles().contains(roleEnum.ADMIN)) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", user.getId());
                item.put("username", user.getUsername());
                result.add(item);
            }
        }
        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Получить пользователя по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Пользователь найден",
                            content = @Content(schema = @Schema(implementation = UserModel.class))),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID пользователя", required = true, example = "1") @PathVariable Long id) {
        UserModel user = userService.findById(id);
        if (user == null) {
            return notFound(id);
        }
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Создать пользователя",
            description = "Создаёт пользователя с указанными ролями. Пароль сохраняется в виде BCrypt-хэша.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Пользователь создан",
                            content = @Content(schema = @Schema(implementation = UserModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody UserCreateRequest req) {
        Map<String, String> errors = new HashMap<>();
        if (userRepository.findByUsername(req.username).isPresent()) {
            errors.put("username", "Пользователь с таким логином уже существует");
        }
        if (userRepository.findByEmail(req.email).isPresent()) {
            errors.put("email", "Пользователь с таким email уже существует");
        }
        Set<roleEnum> roles = parseRoles(req.roles, errors);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        UserModel user = new UserModel();
        user.setUsername(req.username);
        user.setEmail(req.email);
        user.setPassword(req.password);
        user.setRegistrationDate(LocalDate.now());
        user.setRating(0);
        user.setActive(true);
        user.setRoles(roles);
        UserModel saved = userService.addUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.findById(saved.getId()));
    }

    @Operation(
            summary = "Обновить пользователя",
            description = "Меняет логин, email, рейтинг и признак активности. Роли меняются отдельным запросом.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Пользователь обновлён",
                            content = @Content(schema = @Schema(implementation = UserModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID пользователя", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest req) {
        UserModel user = userService.findById(id);
        if (user == null) {
            return notFound(id);
        }
        Map<String, String> errors = new HashMap<>();
        UserModel sameName = userRepository.findByUsername(req.username).orElse(null);
        if (sameName != null && !sameName.getId().equals(id)) {
            errors.put("username", "Пользователь с таким логином уже существует");
        }
        UserModel sameEmail = userRepository.findByEmail(req.email).orElse(null);
        if (sameEmail != null && !sameEmail.getId().equals(id)) {
            errors.put("email", "Пользователь с таким email уже существует");
        }
        if (req.active != null && !req.active && isCurrentUser(user)) {
            errors.put("active", "Нельзя отключить собственный аккаунт");
        }
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        user.setUsername(req.username);
        user.setEmail(req.email);
        if (req.rating != null) {
            user.setRating(req.rating);
        }
        if (req.active != null) {
            user.setActive(req.active);
        }
        userService.updateUser(user);
        return ResponseEntity.ok(userService.findById(id));
    }

    @Operation(
            summary = "Изменить роли пользователя",
            description = "Полностью заменяет набор ролей (USER, TEACHER, ADMIN). " +
                    "Администратор не может снять роль ADMIN у самого себя.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Роли обновлены",
                            content = @Content(schema = @Schema(implementation = UserModel.class))),
                    @ApiResponse(responseCode = "400", description = "Неизвестная роль или пустой список"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
            }
    )
    @PutMapping("/{id}/roles")
    public ResponseEntity<?> updateRoles(
            @Parameter(description = "ID пользователя", required = true, example = "3") @PathVariable Long id,
            @Valid @RequestBody RolesRequest req) {
        UserModel user = userService.findById(id);
        if (user == null) {
            return notFound(id);
        }
        Map<String, String> errors = new HashMap<>();
        Set<roleEnum> roles = parseRoles(req.roles, errors);
        if (errors.isEmpty() && isCurrentUser(user) && !roles.contains(roleEnum.ADMIN)) {
            errors.put("roles", "Нельзя снять роль ADMIN у самого себя");
        }
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        user.setRoles(roles);
        userService.updateUser(user);
        return ResponseEntity.ok(userService.findById(id));
    }

    @Operation(
            summary = "Удалить пользователя",
            description = "Нельзя удалить самого себя и пользователя, у которого есть уроки.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Пользователь удалён"),
                    @ApiResponse(responseCode = "400", description = "Нельзя удалить себя"),
                    @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
                    @ApiResponse(responseCode = "409", description = "У пользователя есть связанные уроки")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID пользователя", required = true, example = "3") @PathVariable Long id) {
        UserModel user = userService.findById(id);
        if (user == null) {
            return notFound(id);
        }
        if (isCurrentUser(user)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Нельзя удалить собственный аккаунт"));
        }
        practiceService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private Set<roleEnum> parseRoles(List<String> names, Map<String, String> errors) {
        Set<roleEnum> roles = new HashSet<>();
        if (names == null) {
            errors.put("roles", "Укажите хотя бы одну роль");
            return roles;
        }
        for (String name : names) {
            try {
                roles.add(roleEnum.valueOf(name));
            } catch (IllegalArgumentException e) {
                errors.put("roles", "Неизвестная роль: " + name);
            }
        }
        return roles;
    }

    private boolean isCurrentUser(UserModel user) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && user.getUsername().equals(auth.getName());
    }

    private ResponseEntity<?> notFound(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Пользователь с ID " + id + " не найден"));
    }
}
