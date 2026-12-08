package com.example.demo.repository;

import com.example.demo.model.SolvedExerciseModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolvedExerciseRepository extends JpaRepository<SolvedExerciseModel, Long> {
    boolean existsByUser_IdAndExercise_Id(Long userId, Integer exerciseId);

    List<SolvedExerciseModel> findByUser_Id(Long userId);

    @Modifying
    @Query("delete from SolvedExerciseModel s where s.exercise.id = :exerciseId")
    void deleteByExerciseId(@Param("exerciseId") Integer exerciseId);

    @Modifying
    @Query("delete from SolvedExerciseModel s where s.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
