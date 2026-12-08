package com.example.demo.api;

import com.example.demo.model.ChessPositionModel;
import com.example.demo.model.MoveModel;
import com.example.demo.service.ChessPositionService;
import com.example.demo.service.MoveService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Ходы", description = "CRUD для шахматных ходов. " +
        "Каждый ход принадлежит позиции (positionId) и содержит нотацию, оценку движка и пометку лучшего хода.")
@RestController
@RequestMapping("/api/moves")
@SecurityRequirement(name = "bearerAuth")
public class MoveApiController {
    @Autowired private MoveService moveService;
    @Autowired private ChessPositionService positionService;

    @Schema(description = "Тело запроса для создания/обновления хода")
    public static class MoveRequest {
        @Schema(description = "Нотация хода (алгебраическая)", example = "e4")
        @NotBlank(message = "Нотация хода обязательна")
        @Size(max = 10, message = "Максимум 10 символов")
        public String moveNotation;

        @Schema(description = "Порядковый номер хода в последовательности", example = "1")
        @NotNull(message = "Порядок хода обязателен")
        @Positive(message = "Порядок должен быть > 0")
        public Integer moveOrder;

        @Schema(description = "Является ли ход лучшим: Да или Нет", example = "Да")
        @NotBlank(message = "Укажите, является ли ход лучшим")
        @Pattern(regexp = "^(Да|Нет)$", message = "Допустимо: Да или Нет")
        public String isBestMove;

        @Schema(description = "Объяснение хода", example = "Занятие центра пешкой — сильнейшее начало")
        @NotBlank(message = "Объяснение обязательно")
        @Size(max = 300, message = "Максимум 300 символов")
        public String explanation;

        @Schema(description = "Оценка позиции движком (от -10.00 до +10.00)", example = "0.3")
        @NotNull(message = "Оценка обязательна")
        @DecimalMin(value = "-10.00", message = "Минимум -10.00")
        @DecimalMax(value = "10.00", message = "Максимум 10.00")
        public Double evaluation;

        @Schema(description = "ID шахматной позиции (должна существовать)", example = "1")
        @NotNull(message = "ID позиции обязателен")
        @Positive(message = "ID должен быть > 0")
        public Integer positionId;
    }

    @Operation(
            summary = "Получить все ходы",
            description = "Возвращает список всех ходов. Фильтр по нотации хода.",
            parameters = @Parameter(name = "notation", description = "Фильтр по нотации", example = "e4"),
            responses = @ApiResponse(responseCode = "200", description = "Список ходов",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MoveModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<MoveModel>> getAll(@RequestParam(required = false) String notation) {
        if (notation != null && !notation.isBlank()) {
            return ResponseEntity.ok(moveService.findByMoveNotation(notation));
        }
        return ResponseEntity.ok(moveService.findAll());
    }

    @Operation(
            summary = "Получить ход по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ход найден",
                            content = @Content(schema = @Schema(implementation = MoveModel.class))),
                    @ApiResponse(responseCode = "404", description = "Ход не найден")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID хода", required = true, example = "1") @PathVariable Integer id) {
        MoveModel move = moveService.findById(id);
        if (move == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Ход с ID " + id + " не найден"));
        }
        return ResponseEntity.ok(move);
    }

    @Operation(
            summary = "Создать ход",
            description = "isBestMove: Да | Нет. evaluation: от -10.00 до 10.00. positionId должен существовать.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Ход создан",
                            content = @Content(schema = @Schema(implementation = MoveModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody MoveRequest req) {
        if (positionService.findById(req.positionId) == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("positionId", "Позиция с ID " + req.positionId + " не найдена"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(moveService.findById(moveService.addMove(build(req)).getId()));
    }

    @Operation(
            summary = "Обновить ход",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ход обновлён",
                            content = @Content(schema = @Schema(implementation = MoveModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Ход не найден")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID хода", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody MoveRequest req) {
        if (moveService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Ход с ID " + id + " не найден"));
        }
        if (positionService.findById(req.positionId) == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("positionId", "Позиция с ID " + req.positionId + " не найдена"));
        }
        MoveModel move = build(req);
        move.setId(id);
        return ResponseEntity.ok(moveService.findById(moveService.updateMove(move).getId()));
    }

    @Operation(
            summary = "Удалить ход",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Ход удалён"),
                    @ApiResponse(responseCode = "404", description = "Ход не найден")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID хода", required = true, example = "1") @PathVariable Integer id) {
        if (moveService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Ход с ID " + id + " не найден"));
        }
        moveService.deleteMove(id);
        return ResponseEntity.noContent().build();
    }

    private MoveModel build(MoveRequest req) {
        MoveModel move = new MoveModel();
        move.setMoveNotation(req.moveNotation);
        move.setMoveOrder(req.moveOrder);
        move.setIsBestMove(req.isBestMove);
        move.setExplanation(req.explanation);
        move.setEvaluation(req.evaluation);
        ChessPositionModel pos = new ChessPositionModel();
        pos.setId(req.positionId);
        move.setPosition(pos);
        return move;
    }
}
