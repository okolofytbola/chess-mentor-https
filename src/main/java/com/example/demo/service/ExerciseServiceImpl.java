package com.example.demo.service;

import com.example.demo.model.ExerciseModel;
import com.example.demo.repository.ExerciseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExerciseServiceImpl implements ExerciseService {
    private final ExerciseRepository exerciseRepository;

    public ExerciseServiceImpl(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    @Override
    public List<ExerciseModel> findAll() {
        return exerciseRepository.findAll();
    }

    @Override
    public List<ExerciseModel> findAll(int page, int size) {
        return exerciseRepository.findAll();
    }

    @Override
    public ExerciseModel findById(int id) {
        return exerciseRepository.findById(id).orElse(null);
    }

    @Override
    public List<ExerciseModel> findByExerciseName(String name) {
        return exerciseRepository.findByExerciseNameContainingIgnoreCase(name);
    }

    @Override
    public List<ExerciseModel> findByLessonId(int lessonId) {
        return exerciseRepository.findByLesson_Id(lessonId);
    }

    @Override
    public ExerciseModel addExercise(ExerciseModel exercise) {
        return exerciseRepository.save(exercise);
    }

    @Override
    public ExerciseModel updateExercise(ExerciseModel exercise) {
        return exerciseRepository.save(exercise);
    }

    @Override
    public void deleteExercise(int id) {
        exerciseRepository.deleteById(id);
    }
}