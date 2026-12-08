package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Exercise")
public class ExerciseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Exercise")
    private Integer id;

    @Column(name = "Exercise_Name", nullable = false)
    @NotBlank(message = "Название упражнения обязательно")
    @Size(max = 50, message = "Максимум 50 символов")
    private String exerciseName;

    @Column(name = "Exercise_Description", nullable = false)
    @NotBlank(message = "Описание обязательно")
    @Size(max = 300, message = "Максимум 300 символов")
    private String description;

    @Column(name = "Difficulty_Level", nullable = false)
    @NotBlank(message = "Сложность обязательна")
    @Pattern(regexp = "^(Легкая|Средняя|Сложная)$", message = "Допустимо: Легкая, Средняя или Сложная")
    private String difficultyLevel;

    @Column(name = "Solution_Notation", nullable = false)
    @NotBlank(message = "Нотация решения обязательна")
    @Size(max = 100, message = "Максимум 100 символов")
    private String solutionNotation;

    @Column(name = "Created_Date", nullable = false)
    @NotNull(message = "Дата обязательна")
    @PastOrPresent(message = "Дата не может быть в будущем")
    private LocalDate createdDate;

    @ManyToOne
    @JoinColumn(name = "ID_Lesson", nullable = false)
    private LessonModel lesson;

    @ManyToOne
    @JoinColumn(name = "ID_Position", nullable = false)
    private ChessPositionModel position;

    public ExerciseModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }

    public String getSolutionNotation() { return solutionNotation; }
    public void setSolutionNotation(String solutionNotation) { this.solutionNotation = solutionNotation; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    public LessonModel getLesson() { return lesson; }
    public void setLesson(LessonModel lesson) { this.lesson = lesson; }

    public ChessPositionModel getPosition() { return position; }
    public void setPosition(ChessPositionModel position) { this.position = position; }
}
