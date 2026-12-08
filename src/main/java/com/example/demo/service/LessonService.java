package com.example.demo.service;

import com.example.demo.model.LessonModel;
import java.util.List;

public interface LessonService {
    List<LessonModel> findAll();
    List<LessonModel> findAll(int page, int size);
    LessonModel findById(int id);
    List<LessonModel> findByLessonName(String name);
    LessonModel addLesson(LessonModel lesson);
    LessonModel updateLesson(LessonModel lesson);
    void deleteLesson(int id);
}