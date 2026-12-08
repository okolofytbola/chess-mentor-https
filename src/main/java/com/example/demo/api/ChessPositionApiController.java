package com.example.demo.api;

import com.example.demo.model.ChessPositionModel;
import com.example.demo.model.LessonModel;
import com.example.demo.service.ChessPositionService;
import com.example.demo.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Шахматные позиции", description = "CRUD для позиций (FEN-нотация). " +
        "Каждая позиция принадлежит уроку. Поддерживается поиск по FEN-строке.")
@RestController
@RequestMapping("/api/chess-positions")
@SecurityRequirement(name = "bearerAuth")
public class ChessPositionApiController {
    @Autowired private ChessPositionService positionService;
    @Autowired private LessonService lessonService;

    @Schema(description = "Тело запроса для создания/обновления позиции")
    public static class PositionRequest {
        @Schema(description = "FEN-нотация позиции", example = "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1")
        @NotBlank(message = "FEN обязателен")
        @Size(max = 100, message = "Максимум 100 символов")
        public String fenNotation;

        @Schema(description = "Описание позиции", example = "Начальная позиция после 1.e4")
        @NotBlank(message = "Описание позиции обязательно")
        @Size(max = 200, message = "Максимум 200 символов")
        public String positionDescription;

        @Schema(description = "Номер хода в партии", example = "1")
        @NotNull(message = "Номер хода обязателен")
        @Positive(message = "Номер хода должен быть > 0")
        public Integer moveNumber;

        @Schema(description = "ID урока (должен существовать)", example = "1")
        @NotNull(message = "ID урока обязателен")
        @Positive(message = "ID должен быть > 0")
        public Integer lessonId;
    }

    @Operation(
            summary = "Получить все позиции",
            description = "Возвращает список всех шахматных позиций. Фильтр по части FEN-строки.",
            parameters = @Parameter(name = "fen", description = "Фильтр по части FEN", example = "rnbq"),
            responses = @ApiResponse(responseCode = "200", description = "Список позиций",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ChessPositionModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<ChessPositionModel>> getAll(@RequestParam(required = false) String fen) {
        if (fen != null && !fen.isBlank()) {
            return ResponseEntity.ok(positionService.findByFenNotation(fen));
        }
        return ResponseEntity.ok(positionService.findAll());
    }

    @Operation(
            summary = "Получить позицию по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Позиция найдена",
                            content = @Content(schema = @Schema(implementation = ChessPositionModel.class))),
                    @ApiResponse(responseCode = "404", description = "Позиция не найдена")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID позиции", required = true, example = "1") @PathVariable Integer id) {
        ChessPositionModel pos = positionService.findById(id);
        if (pos == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Позиция с ID " + id + " не найдена"));
        }
        return ResponseEntity.ok(pos);
    }

    @Operation(
            summary = "Создать позицию",
            description = "Создаёт новую шахматную позицию. lessonId должен ссылаться на существующий урок.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Позиция создана",
                            content = @Content(schema = @Schema(implementation = ChessPositionModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody PositionRequest req) {
        if (lessonService.findById(req.lessonId) == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("lessonId", "Урок с ID " + req.lessonId + " не найден"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(positionService.findById(positionService.addPosition(build(req)).getId()));
    }

    @Operation(
            summary = "Обновить позицию",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Позиция обновлена",
                            content = @Content(schema = @Schema(implementation = ChessPositionModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Позиция не найдена")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID позиции", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody PositionRequest req) {
        if (positionService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Позиция с ID " + id + " не найдена"));
        }
        if (lessonService.findById(req.lessonId) == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("lessonId", "Урок с ID " + req.lessonId + " не найден"));
        }
        ChessPositionModel pos = build(req);
        pos.setId(id);
        return ResponseEntity.ok(positionService.findById(positionService.updatePosition(pos).getId()));
    }

    @Operation(
            summary = "Удалить позицию",
            description = "Нельзя удалить позицию, к которой привязаны ходы или упражнения.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Позиция удалена"),
                    @ApiResponse(responseCode = "404", description = "Позиция не найдена")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID позиции", required = true, example = "1") @PathVariable Integer id) {
        if (positionService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Позиция с ID " + id + " не найдена"));
        }
        positionService.deletePosition(id);
        return ResponseEntity.noContent().build();
    }

    private ChessPositionModel build(PositionRequest req) {
        ChessPositionModel pos = new ChessPositionModel();
        pos.setFenNotation(req.fenNotation);
        pos.setPositionDescription(req.positionDescription);
        pos.setMoveNumber(req.moveNumber);
        LessonModel lesson = new LessonModel();
        lesson.setId(req.lessonId);
        pos.setLesson(lesson);
        return pos;
    }
}
