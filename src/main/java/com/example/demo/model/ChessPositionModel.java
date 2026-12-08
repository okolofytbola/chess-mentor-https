package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Chess_Position")
public class ChessPositionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Position")
    private Integer id;

    @Column(name = "FEN_Notation", nullable = false)
    @NotBlank(message = "FEN обязателен")
    @Size(max = 100, message = "Максимум 100 символов")
    private String fenNotation;

    @Column(name = "Position_Description", nullable = false)
    @NotBlank(message = "Описание позиции обязательно")
    @Size(max = 200, message = "Максимум 200 символов")
    private String positionDescription;

    @Column(name = "Move_Number", nullable = false)
    @NotNull(message = "Номер хода обязателен")
    @Positive(message = "Номер хода должен быть > 0")
    private Integer moveNumber;

    @ManyToOne
    @JoinColumn(name = "ID_Lesson", nullable = false)
    private LessonModel lesson;

    public ChessPositionModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getFenNotation() { return fenNotation; }
    public void setFenNotation(String fenNotation) { this.fenNotation = fenNotation; }

    public String getPositionDescription() { return positionDescription; }
    public void setPositionDescription(String positionDescription) { this.positionDescription = positionDescription; }

    public Integer getMoveNumber() { return moveNumber; }
    public void setMoveNumber(Integer moveNumber) { this.moveNumber = moveNumber; }

    public LessonModel getLesson() { return lesson; }
    public void setLesson(LessonModel lesson) { this.lesson = lesson; }
}
