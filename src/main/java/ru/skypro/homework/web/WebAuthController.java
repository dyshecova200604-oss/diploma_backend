package ru.skypro.homework.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.service.AuthService;

/**
 * Веб-страницы логина и регистрации. Сама проверка логина/пароля при входе
 * выполняется Spring Security (форма логина настроена в {@code SecurityConfig}),
 * этот контроллер только показывает HTML-страницы и обрабатывает регистрацию.
 */
@Controller
@RequiredArgsConstructor
public class WebAuthController {

    private final AuthService authService;

    /**
     * Страница входа.
     *
     * @param error  присутствует в query-параметрах, если предыдущая попытка входа не удалась
     * @param logout присутствует в query-параметрах после выхода из системы
     */
    @GetMapping("/app/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                             @RequestParam(value = "logout", required = false) String logout,
                             Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Неверный email или пароль");
        }
        if (logout != null) {
            model.addAttribute("infoMessage", "Вы вышли из системы");
        }
        return "login";
    }

    /**
     * Страница регистрации (форма).
     */
    @GetMapping("/app/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("register")) {
            Register register = new Register();
            register.setRole(Role.USER);
            model.addAttribute("register", register);
        }
        return "register";
    }

    /**
     * Обработка отправленной формы регистрации.
     *
     * @param register данные нового пользователя
     */
    @PostMapping("/app/register")
    public String registerSubmit(@ModelAttribute("register") Register register, Model model) {
        boolean success = authService.register(register);
        if (!success) {
            model.addAttribute("errorMessage", "Пользователь с таким email уже зарегистрирован");
            return "register";
        }
        return "redirect:/app/login?registered";
    }
}
