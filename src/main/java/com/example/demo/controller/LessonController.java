package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LessonController {

    @GetMapping("/lessons")
    public String lessons(Model model) {
        model.addAttribute("entity", "lessons");
        return "crud";
    }

    @GetMapping("/theory")
    public String theory() {
        return "theory";
    }

    @GetMapping("/theory/{id}")
    public String theoryView() {
        return "lessonView";
    }
}
