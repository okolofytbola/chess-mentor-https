package com.example.demo.api;

import com.example.demo.model.ExerciseModel;
import com.example.demo.model.MoveModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ExerciseService;
import com.example.demo.service.MoveService;
import com.example.demo.service.PracticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Практика", description = "Решение шахматных задач из уроков: проверка хода, рейтинг и прогресс пользователя")
@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
public class PracticeApiController {

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExerciseService exerciseService;

    @Autowired
    private MoveService moveService;

    @Schema(description = "Ход, который предлагает пользователь")
    public static class MoveAnswer {
        @Schema(description = "Ход в стандартной алгебраической записи (SAN)", example = "Nf7+")
        @NotBlank(message = "Ход обязателен")
        @Size(max = 20, message = "Максимум 20 символов")
        public String move;
    }

    @Operation(
            summary = "Текущий пользователь",
            description = "Логин, роли, рейтинг и количество решённых задач того, кто выполняет запрос.",
            responses = @ApiResponse(responseCode = "200", description = "Данные текущего пользователя")
    )
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        UserModel user = currentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Требуется авторизация"));
        }
        List<String> roles = new ArrayList<>();
        for (GrantedAuthority authority : user.getAuthorities()) {
            roles.add(authority.getAuthority());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("roles", roles);
        result.put("rating", user.getRating());
        result.put("solvedCount", practiceService.solvedExerciseIds(user.getId()).size());
        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Мой прогресс",
            description = "Список ID упражнений, которые текущий пользователь уже решил.",
            responses = @ApiResponse(responseCode = "200", description = "ID решённых упражнений")
    )
    @GetMapping("/practice/progress")
    public ResponseEntity<?> progress() {
        UserModel user = currentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Требуется авторизация"));
        }
        Map<String, Object> result = new HashMap<>();
        result.put("rating", user.getRating());
        result.put("solved", practiceService.solvedExerciseIds(user.getId()));
        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Проверить ход в задаче",
            description = "Сравнивает ход пользователя с решением упражнения. За первое верное решение начисляются " +
                    "очки рейтинга: 10 за лёгкую, 20 за среднюю и 30 за сложную задачу.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Результат проверки (correct = true/false)"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Упражнение не найдено")
            }
    )
    @PostMapping("/practice/exercises/{id}/check")
    public ResponseEntity<?> check(
            @Parameter(description = "ID упражнения", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody MoveAnswer answer) {
        UserModel user = currentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Требуется авторизация"));
        }
        PracticeService.CheckResult result = practiceService.check(user.getId(), id, answer.move);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Упражнение с ID " + id + " не найдено"));
        }
        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Разбор задачи",
            description = "Возвращает позицию, решение и пояснения к ходам. Доступно после решения задачи " +
                    "или ролям TEACHER и ADMIN.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Разбор задачи"),
                    @ApiResponse(responseCode = "403", description = "Задача ещё не решена"),
                    @ApiResponse(responseCode = "404", description = "Упражнение не найдено")
            }
    )
    @GetMapping("/practice/exercises/{id}/review")
    public ResponseEntity<?> review(
            @Parameter(description = "ID упражнения", required = true, example = "1") @PathVariable Integer id) {
        UserModel user = currentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Требуется авторизация"));
        }
        ExerciseModel exercise = exerciseService.findById(id);
        if (exercise == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Упражнение с ID " + id + " не найдено"));
        }
        boolean editor = false;
        for (GrantedAuthority authority : user.getAuthorities()) {
            if (authority.getAuthority().equals("ADMIN") || authority.getAuthority().equals("TEACHER")) {
                editor = true;
            }
        }
        boolean solved = practiceService.solvedExerciseIds(user.getId()).contains(id);
        if (!solved && !editor) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Разбор откроется после решения задачи"));
        }

        List<Map<String, Object>> moves = new ArrayList<>();
        for (MoveModel move : moveService.findAll()) {
            if (move.getPosition().getId().equals(exercise.getPosition().getId())) {
                Map<String, Object> item = new HashMap<>();
                item.put("notation", move.getMoveNotation());
                item.put("best", "Да".equals(move.getIsBestMove()));
                item.put("explanation", move.getExplanation());
                item.put("order", move.getMoveOrder());
                moves.add(item);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", exercise.getId());
        result.put("fen", exercise.getPosition().getFenNotation());
        result.put("solution", exercise.getSolutionNotation());
        result.put("moves", moves);
        return ResponseEntity.ok(result);
    }

    private UserModel currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }
}
