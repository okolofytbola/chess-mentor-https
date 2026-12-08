package com.example.demo.service;

import com.example.demo.model.ExerciseModel;
import com.example.demo.model.SolvedExerciseModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.ExerciseRepository;
import com.example.demo.repository.SolvedExerciseRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PracticeService {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SolvedExerciseRepository solvedRepository;

    public static class CheckResult {
        private final boolean correct;
        private final boolean alreadySolved;
        private final int points;
        private final int rating;
        private final String message;

        public CheckResult(boolean correct, boolean alreadySolved, int points, int rating, String message) {
            this.correct = correct;
            this.alreadySolved = alreadySolved;
            this.points = points;
            this.rating = rating;
            this.message = message;
        }

        public boolean isCorrect() { return correct; }
        public boolean isAlreadySolved() { return alreadySolved; }
        public int getPoints() { return points; }
        public int getRating() { return rating; }
        public String getMessage() { return message; }
    }

    private String normalize(String move) {
        String result = move.trim().replace("0-0-0", "O-O-O").replace("0-0", "O-O");
        return result.replaceAll("[+#!?\\s]", "");
    }

    private int pointsFor(String difficulty) {
        if ("Сложная".equals(difficulty)) {
            return 30;
        }
        if ("Средняя".equals(difficulty)) {
            return 20;
        }
        return 10;
    }

    @Transactional
    public CheckResult check(Long userId, Integer exerciseId, String move) {
        ExerciseModel exercise = exerciseRepository.findById(exerciseId).orElse(null);
        UserModel user = userRepository.findById(userId).orElse(null);
        if (exercise == null || user == null) {
            return null;
        }

        boolean correct = false;
        String answer = normalize(move);
        for (String variant : exercise.getSolutionNotation().split("\\|")) {
            if (normalize(variant).equals(answer)) {
                correct = true;
            }
        }

        if (!correct) {
            return new CheckResult(false, false, 0, user.getRating(), "Неверно, попробуйте другой ход");
        }

        if (solvedRepository.existsByUser_IdAndExercise_Id(userId, exerciseId)) {
            return new CheckResult(true, true, 0, user.getRating(), "Верно! Это упражнение вы уже решили раньше");
        }

        int points = pointsFor(exercise.getDifficultyLevel());
        SolvedExerciseModel solved = new SolvedExerciseModel();
        solved.setUser(user);
        solved.setExercise(exercise);
        solved.setSolvedAt(LocalDateTime.now());
        solvedRepository.save(solved);

        user.setRating(user.getRating() + points);
        userRepository.save(user);
        return new CheckResult(true, false, points, user.getRating(), "Верно! Рейтинг +" + points);
    }

    public List<Integer> solvedExerciseIds(Long userId) {
        return solvedRepository.findByUser_Id(userId).stream()
                .map(s -> s.getExercise().getId())
                .toList();
    }

    @Transactional
    public void deleteExercise(Integer exerciseId) {
        solvedRepository.deleteByExerciseId(exerciseId);
        exerciseRepository.deleteById(exerciseId);
    }

    @Transactional
    public void deleteUser(Long userId) {
        solvedRepository.deleteByUserId(userId);
        userRepository.deleteById(userId);
    }
}
