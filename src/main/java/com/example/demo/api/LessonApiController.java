package com.example.demo.api;

import com.example.demo.model.CategoryModel;
import com.example.demo.model.LessonModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CategoryService;
import com.example.demo.service.LessonService;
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
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Уроки", description = "CRUD для уроков шахматной платформы. " +
        "Для создания укажите categoryId существующей категории, автор (userId) по умолчанию текущий пользователь.")
@RestController
@RequestMapping("/api/lessons")
@SecurityRequirement(name = "bearerAuth")
public class LessonApiController {
    @Autowired private LessonService lessonService;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryService categoryService;

    @Schema(description = "Тело запроса для создания/обновления урока")
    public static class LessonRequest {
        @Schema(description = "Название урока", example = "Итальянская партия")
        @NotBlank(message = "Название обязательно")
        @Size(max = 50, message = "Максимум 50 символов")
        public String lessonName;

        @Schema(description = "Описание урока", example = "Классический дебют для белых")
        @NotBlank(message = "Описание обязательно")
        @Size(max = 100, message = "Максимум 100 символов")
        public String description;

        @Schema(description = "Текст лекции (абзацы разделяются пустой строкой)", example = "Вилка — это одновременное нападение на две фигуры.")
        @NotBlank(message = "Текст лекции обязателен")
        @Size(max = 10000, message = "Максимум 10000 символов")
        public String content;

        @Schema(description = "Ссылка на иллюстрацию: /img/lessons/fork.svg или https://... (необязательно)", example = "/img/lessons/fork.svg")
        @Size(max = 255, message = "Максимум 255 символов")
        @Pattern(regexp = "^$|^(/|https?://).+$", message = "Ссылка должна начинаться с / или http(s)://")
        public String imageUrl;

        @Schema(description = "Уровень сложности: Легкий, Средний или Сложный", example = "Легкий")
        @NotBlank(message = "Сложность обязательна")
        @Pattern(regexp = "^(Легкий|Средний|Сложный)$", message = "Допустимо: Легкий, Средний или Сложный")
        public String difficultyLevel;

        @Schema(description = "Дата создания (не в будущем)", example = "2024-01-15")
        @NotNull(message = "Дата обязательна")
        @PastOrPresent(message = "Дата не может быть в будущем")
        public LocalDate createdDate;

        @Schema(description = "ID автора урока. Если не указан, автором станет текущий пользователь", example = "1")
        @Positive(message = "ID должен быть > 0")
        public Long userId;

        @Schema(description = "ID категории (должна существовать)", example = "1")
        @NotNull(message = "ID категории обязателен")
        @Positive(message = "ID должен быть > 0")
        public Integer categoryId;
    }

    @Operation(
            summary = "Получить все уроки",
            description = "Возвращает список всех уроков. Опционально фильтрует по части названия.",
            parameters = @Parameter(name = "name", description = "Фильтр по части названия", example = "дебют"),
            responses = @ApiResponse(responseCode = "200", description = "Список уроков",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LessonModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<LessonModel>> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(lessonService.findByLessonName(name));
        }
        return ResponseEntity.ok(lessonService.findAll());
    }

    @Operation(
            summary = "Получить урок по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Урок найден",
                            content = @Content(schema = @Schema(implementation = LessonModel.class))),
                    @ApiResponse(responseCode = "404", description = "Урок не найден")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID урока", required = true, example = "1") @PathVariable Integer id) {
        LessonModel lesson = lessonService.findById(id);
        if (lesson == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Урок с ID " + id + " не найден"));
        }
        return ResponseEntity.ok(lesson);
    }

    @Operation(
            summary = "Создать урок",
            description = "Создаёт новый урок. difficultyLevel: Легкий | Средний | Сложный. " +
                    "userId и categoryId должны ссылаться на существующие записи.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Урок создан",
                            content = @Content(schema = @Schema(implementation = LessonModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации или не найдены связанные сущности")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody LessonRequest req) {
        Map<String, String> errors = validateRelations(authorId(req), req.categoryId);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(errors);

        LessonModel lesson = buildLesson(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.findById(lessonService.addLesson(lesson).getId()));
    }

    @Operation(
            summary = "Обновить урок",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Урок обновлён",
                            content = @Content(schema = @Schema(implementation = LessonModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Урок не найден")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID урока", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody LessonRequest req) {
        if (lessonService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Урок с ID " + id + " не найден"));
        }
        Map<String, String> errors = validateRelations(authorId(req), req.categoryId);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(errors);

        LessonModel lesson = buildLesson(req);
        lesson.setId(id);
        return ResponseEntity.ok(lessonService.findById(lessonService.updateLesson(lesson).getId()));
    }

    @Operation(
            summary = "Удалить урок",
            description = "Нельзя удалить урок, к которому привязаны упражнения, позиции или видео.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Урок удалён"),
                    @ApiResponse(responseCode = "404", description = "Урок не найден")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID урока", required = true, example = "1") @PathVariable Integer id) {
        if (lessonService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Урок с ID " + id + " не найден"));
        }
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    private Long authorId(LessonRequest req) {
        if (req.userId != null) return req.userId;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserModel current = userRepository.findByUsername(auth.getName()).orElse(null);
        return current == null ? null : current.getId();
    }

    private Map<String, String> validateRelations(Long userId, Integer categoryId) {
        Map<String, String> errors = new HashMap<>();
        if (userId == null || userService.findById(userId) == null)
            errors.put("userId", "Пользователь с ID " + userId + " не найден");
        if (categoryService.findById(categoryId) == null)
            errors.put("categoryId", "Категория с ID " + categoryId + " не найдена");
        return errors;
    }

    private LessonModel buildLesson(LessonRequest req) {
        LessonModel lesson = new LessonModel();
        lesson.setLessonName(req.lessonName);
        lesson.setDescription(req.description);
        lesson.setContent(req.content);
        lesson.setImageUrl(req.imageUrl == null || req.imageUrl.isBlank() ? null : req.imageUrl.trim());
        lesson.setDifficultyLevel(req.difficultyLevel);
        lesson.setCreatedDate(req.createdDate);
        UserModel user = new UserModel();
        user.setId(authorId(req));
        lesson.setUser(user);
        CategoryModel cat = new CategoryModel();
        cat.setId(req.categoryId);
        lesson.setCategory(cat);
        return lesson;
    }
}
