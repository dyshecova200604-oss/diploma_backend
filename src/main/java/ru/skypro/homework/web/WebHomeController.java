package ru.skypro.homework.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Главная страница приложения. Просто перенаправляет на список объявлений.
 */
@Controller
public class WebHomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/app/ads";
    }
}
