package com.example.demo.api;

import com.example.demo.model.CategoryModel;
import com.example.demo.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Категории", description = "CRUD для категорий шахматного материала (дебют, миттельшпиль, эндшпиль и т.д.)")
@RestController
@RequestMapping("/api/categories")
@SecurityRequirement(name = "bearerAuth")
public class CategoryApiController {
    @Autowired
    private CategoryService categoryService;

    @Operation(
            summary = "Получить все категории",
            description = "Возвращает список всех категорий. Можно фильтровать по части названия.",
            parameters = @Parameter(name = "name", description = "Фильтр по части названия категории", example = "дебют"),
            responses = @ApiResponse(responseCode = "200", description = "Список категорий",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryModel.class))))
    )
    @GetMapping
    public ResponseEntity<List<CategoryModel>> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return ResponseEntity.ok(categoryService.findByCategoryName(name));
        }
        return ResponseEntity.ok(categoryService.findAll());
    }

    @Operation(
            summary = "Получить категорию по ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Категория найдена",
                            content = @Content(schema = @Schema(implementation = CategoryModel.class))),
                    @ApiResponse(responseCode = "404", description = "Категория не найдена")
            }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @Parameter(description = "ID категории", required = true, example = "1") @PathVariable Integer id) {
        CategoryModel cat = categoryService.findById(id);
        if (cat == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Категория с ID " + id + " не найдена"));
        }
        return ResponseEntity.ok(cat);
    }

    @Operation(
            summary = "Создать категорию",
            description = "Поля: categoryName (до 30 симв., уникальное), description (до 100 симв.). Оба обязательны.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Категория создана",
                            content = @Content(schema = @Schema(implementation = CategoryModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации")
            }
    )
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CategoryModel category) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.findById(categoryService.addCategory(category).getId()));
    }

    @Operation(
            summary = "Обновить категорию",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Категория обновлена",
                            content = @Content(schema = @Schema(implementation = CategoryModel.class))),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
                    @ApiResponse(responseCode = "404", description = "Категория не найдена")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @Parameter(description = "ID категории", required = true, example = "1") @PathVariable Integer id,
            @Valid @RequestBody CategoryModel category) {
        if (categoryService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Категория с ID " + id + " не найдена"));
        }
        category.setId(id);
        return ResponseEntity.ok(categoryService.findById(categoryService.updateCategory(category).getId()));
    }

    @Operation(
            summary = "Удалить категорию",
            description = "Нельзя удалить категорию, если к ней привязаны уроки или видео.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Категория удалена"),
                    @ApiResponse(responseCode = "404", description = "Категория не найдена")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @Parameter(description = "ID категории", required = true, example = "1") @PathVariable Integer id) {
        if (categoryService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Категория с ID " + id + " не найдена"));
        }
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
