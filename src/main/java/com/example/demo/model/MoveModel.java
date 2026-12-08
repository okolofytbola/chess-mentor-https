package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Move")
public class MoveModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Move")
    private Integer id;

    @Column(name = "Move_Notation", nullable = false)
    @NotBlank(message = "Нотация хода обязательна")
    @Size(max = 10, message = "Максимум 10 символов")
    private String moveNotation;

    @Column(name = "Move_Order", nullable = false)
    @NotNull(message = "Порядок хода обязателен")
    @Positive(message = "Порядок должен быть > 0")
    private Integer moveOrder;

    @Column(name = "Is_Best_Move", nullable = false)
    @NotBlank(message = "Укажите, является ли ход лучшим")
    @Pattern(regexp = "^(Да|Нет)$", message = "Допустимо: Да или Нет")
    private String isBestMove;

    @Column(name = "Explanation", nullable = false)
    @NotBlank(message = "Объяснение обязательно")
    @Size(max = 300, message = "Максимум 300 символов")
    private String explanation;

    @Column(name = "Evaluation", nullable = false)
    @NotNull(message = "Оценка обязательна")
    @DecimalMin(value = "-10.00", message = "Минимум -10.00")
    @DecimalMax(value = "10.00", message = "Максимум 10.00")
    private Double evaluation;

    @ManyToOne
    @JoinColumn(name = "ID_Position", nullable = false)
    private ChessPositionModel position;

    public MoveModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getMoveNotation() { return moveNotation; }
    public void setMoveNotation(String moveNotation) { this.moveNotation = moveNotation; }

    public Integer getMoveOrder() { return moveOrder; }
    public void setMoveOrder(Integer moveOrder) { this.moveOrder = moveOrder; }

    public String getIsBestMove() { return isBestMove; }
    public void setIsBestMove(String isBestMove) { this.isBestMove = isBestMove; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public Double getEvaluation() { return evaluation; }
    public void setEvaluation(Double evaluation) { this.evaluation = evaluation; }

    public ChessPositionModel getPosition() { return position; }
    public void setPosition(ChessPositionModel position) { this.position = position; }
}
