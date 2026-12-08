package com.example.demo.api;

import com.example.demo.model.ChessPositionModel;
import com.example.demo.model.ExerciseModel;
import com.example.demo.model.LessonModel;
import com.example.demo.service.ChessPositionService;
import com.example.demo.service.ExerciseService;
import com.example.demo.service.LessonService;
import com.example.demo.service.PracticeService;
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
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "Упражнения", description = "CRUD для шахматных упражнений. " +
        "Каждое упражнение привязано к уроку (lessonId) и шахматной позиции (positionId).")
@RestController
@RequestMapping("/api/exercises")
@SecurityRequirement(name = "bearerAuth")
public class ExerciseApiController {
    @Autowired private ExerciseService exerciseService;
    @Autowired private LessonService lessonService;
    @Autowired private ChessPositionService positionService;
    @Autowired private PracticeService practiceService;

    @Schema(description = "Тело запроса для создания/обновления упражнения")
    public static class ExerciseRequest {
        @Schema(description = "Название упражнения", example = "Найти мат в 2 хода")
        @NotBlank(message = "Название упражнения обязательно")
        @Size(max = 50, message = "Максимум 50 символов")
        public String exerciseName;

        @Schema(description = "Описание упражнения", example = "Белые начинают и дают мат в 2 хода")
        @NotBlank(message = "Описание обязательно")
        @Size(max = 300, message = "Максимум 300 символов")
        public String description;

        @Schema(description = "Сложность: Легкая, Средняя или Сложная", example = "Средняя")
        @NotBlank(message = "Сложность обязательна")
        @Pattern(regexp = "^(Легкая|Средняя|Сложная)$", message = "Допустимо: Легкая, Средняя или Сложная")
        public String difficultyLevel;

        @Schema(description = "Нотация решения", example = "1.Фh5+ Kd6 2.Фd5#")
        @NotBlank(message = "Нотация решения обязательна")
        @Size(max = 100, message = "Максимум 100 символов")
        public String solutionNotation;

        @Schema(description = "Дата создания (не в будущем)", example = "2024-03-10")
        @NotNull(message = "Дата обязательна")
        @PastOrPresent(message = "Дата не может быть в будущем")
        public LocalDate createdDate;

        @Schema(description = "ID урока (должен существовать)", example = "1")
        @NotNull(message = "ID урока обязателен")
        @Positive(message = "ID должен быть > 0")
        public Integer lessonId;

        @Schema(description = "ID шахматной позиции (должна существовать)", example = "1")
        @NotNull(message = "ID позиции обязателен")
        @Positive(message = "ID должен быть > 0")
        public Integer positionId;
    }

    @Operation(
            summary = "Получить все упражнения",
            description = "Возвращает список всех упражнений. Фильтр по части названия.",
            parameters = {
                    @Parameter(name = "name", description = "Фильтр по названию", example = "мат"),
                    @Parameter(name = "lessonId", description = "Только упражнения этого урока", example = "1")
            },
            responses = @ApiResponse(responseCode = "200", description = "Список упражнений",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ExerciseModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<ExerciseModel>> getAll(@RequestParam(required = false) String name,
                                                      @RequestParam(required = false) Integer lessonId) {
        List<ExerciseModel> list;
        if (name != null && !name.isBlank()) {
            list = exerciseService.findByExerciseName(name);
        } else if (lessonId != null) {
            list = exerciseService.findByLessonId(lessonId);
        } else {
            list = exerciseService.findAll();
        }
        for (ExerciseModel item : list) {
            hideSolution(item);
        }
        return ResponseEntity.ok(list);
    }

    @Operation(
            summary = "Получить упражнение по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Упражнение найдено",
                            content = @Content(schema = @Schema(implementation = ExerciseModel.class))),
                    @ApiResponse(responseCode = "404", description = "Упражнение не найдено")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID упражнения", required = true, example = "1") @PathVariable Integer id) {
        ExerciseModel ex = exerciseService.findById(id);
        if (ex == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Упражнение с ID " + id + " не найдено"));
        }
        return ResponseEntity.ok(hideSolution(ex));
    }

    @Operation(
            summary = "Создать упражнение",
            description = "difficultyLevel: Легкая | Средняя | Сложная. " +
                    "lessonId и positionId должны существовать в БД.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Упражнение создано",
                            content = @Content(schema = @Schema(implementation = ExerciseModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ExerciseRequest req) {
        Map<String, String> errors = validateRelations(req);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(errors);
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.findById(exerciseService.addExercise(build(req)).getId()));
    }

    @Operation(
            summary = "Обновить упражнение",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Упражнение обновлено",
                            content = @Content(schema = @Schema(implementation = ExerciseModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Упражнение не найдено")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID упражнения", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody ExerciseRequest req) {
        if (exerciseService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Упражнение с ID " + id + " не найдено"));
        }
        Map<String, String> errors = validateRelations(req);
        if (!errors.isEmpty()) return ResponseEntity.badRequest().body(errors);
        ExerciseModel ex = build(req);
        ex.setId(id);
        return ResponseEntity.ok(exerciseService.findById(exerciseService.updateExercise(ex).getId()));
    }

    @Operation(
            summary = "Удалить упражнение",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Упражнение удалено"),
                    @ApiResponse(responseCode = "404", description = "Упражнение не найдено")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID упражнения", required = true, example = "1") @PathVariable Integer id) {
        if (exerciseService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Упражнение с ID " + id + " не найдено"));
        }
        practiceService.deleteExercise(id);
        return ResponseEntity.noContent().build();
    }

    private ExerciseModel hideSolution(ExerciseModel exercise) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean privileged = false;
        if (auth != null) {
            for (GrantedAuthority a : auth.getAuthorities()) {
                if (a.getAuthority().equals("ADMIN") || a.getAuthority().equals("TEACHER")) {
                    privileged = true;
                }
            }
        }
        if (!privileged) {
            exercise.setSolutionNotation(null);
        }
        return exercise;
    }

    private Map<String, String> validateRelations(ExerciseRequest req) {
        Map<String, String> errors = new HashMap<>();
        if (lessonService.findById(req.lessonId) == null)
            errors.put("lessonId", "Урок с ID " + req.lessonId + " не найден");
        if (positionService.findById(req.positionId) == null)
            errors.put("positionId", "Позиция с ID " + req.positionId + " не найдена");
        return errors;
    }

    private ExerciseModel build(ExerciseRequest req) {
        ExerciseModel ex = new ExerciseModel();
        ex.setExerciseName(req.exerciseName);
        ex.setDescription(req.description);
        ex.setDifficultyLevel(req.difficultyLevel);
        ex.setSolutionNotation(req.solutionNotation);
        ex.setCreatedDate(req.createdDate);
        LessonModel lesson = new LessonModel();
        lesson.setId(req.lessonId);
        ex.setLesson(lesson);
        ChessPositionModel pos = new ChessPositionModel();
        pos.setId(req.positionId);
        ex.setPosition(pos);
        return ex;
    }
}
