package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Solved_Exercise",
        uniqueConstraints = @UniqueConstraint(columnNames = {"ID_User", "ID_Exercise"}))
public class SolvedExerciseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Solved")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_User", nullable = false)
    private UserModel user;

    @ManyToOne
    @JoinColumn(name = "ID_Exercise", nullable = false)
    private ExerciseModel exercise;

    @Column(name = "Solved_At", nullable = false)
    private LocalDateTime solvedAt;

    public SolvedExerciseModel() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public ExerciseModel getExercise() { return exercise; }
    public void setExercise(ExerciseModel exercise) { this.exercise = exercise; }

    public LocalDateTime getSolvedAt() { return solvedAt; }
    public void setSolvedAt(LocalDateTime solvedAt) { this.solvedAt = solvedAt; }
}
