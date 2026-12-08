package com.example.demo.service;

import com.example.demo.model.LessonModel;
import com.example.demo.repository.LessonRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {
    private final LessonRepository lessonRepository;

    public LessonServiceImpl(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    @Override
    public List<LessonModel> findAll() {
        return lessonRepository.findAll();
    }

    @Override
    public List<LessonModel> findAll(int page, int size) {
        return lessonRepository.findAll();
    }

    @Override
    public LessonModel findById(int id) {
        return lessonRepository.findById(id).orElse(null);
    }

    @Override
    public List<LessonModel> findByLessonName(String name) {
        return lessonRepository.findByLessonNameContainingIgnoreCase(name);
    }

    @Override
    public LessonModel addLesson(LessonModel lesson) {
        return lessonRepository.save(lesson);
    }

    @Override
    public LessonModel updateLesson(LessonModel lesson) {
        return lessonRepository.save(lesson);
    }

    @Override
    public void deleteLesson(int id) {
        lessonRepository.deleteById(id);
    }
}