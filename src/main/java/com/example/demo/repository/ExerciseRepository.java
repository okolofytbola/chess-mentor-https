package com.example.demo.repository;

import com.example.demo.model.ExerciseModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<ExerciseModel, Integer> {
    List<ExerciseModel> findByExerciseNameContainingIgnoreCase(String name);
    List<ExerciseModel> findByLesson_Id(Integer lessonId);
}