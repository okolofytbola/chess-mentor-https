package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MoveController {

    @GetMapping("/moves")
    public String moves(Model model) {
        model.addAttribute("entity", "moves");
        return "crud";
    }
}
