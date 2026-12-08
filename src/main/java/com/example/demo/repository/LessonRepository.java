package com.example.demo.repository;

import com.example.demo.model.LessonModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<LessonModel, Integer> {
    List<LessonModel> findByLessonNameContainingIgnoreCase(String name);
}