package com.example.demo.service;

import com.example.demo.model.ExerciseModel;
import java.util.List;

public interface ExerciseService {
    List<ExerciseModel> findAll();
    List<ExerciseModel> findAll(int page, int size);
    ExerciseModel findById(int id);
    List<ExerciseModel> findByExerciseName(String name);
    List<ExerciseModel> findByLessonId(int lessonId);
    ExerciseModel addExercise(ExerciseModel exercise);
    ExerciseModel updateExercise(ExerciseModel exercise);
    void deleteExercise(int id);
}