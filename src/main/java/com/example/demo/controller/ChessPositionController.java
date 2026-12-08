package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChessPositionController {

    @GetMapping("/positions")
    public String positions(Model model) {
        model.addAttribute("entity", "positions");
        return "crud";
    }
}
