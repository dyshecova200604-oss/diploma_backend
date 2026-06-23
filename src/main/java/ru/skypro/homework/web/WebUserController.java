package ru.skypro.homework.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.exception.IncorrectPasswordException;
import ru.skypro.homework.service.UserService;

/**
 * Веб-страница профиля текущего пользователя: просмотр и обновление данных,
 * смена пароля, загрузка аватара. Доступна только авторизованным пользователям.
 */
@Controller
@RequestMapping("/app/profile")
@RequiredArgsConstructor
public class WebUserController {

    private final UserService userService;

    @GetMapping
    public String profile(Model model) {
        var current = userService.getCurrentUser();
        model.addAttribute("user", current);
        if (!model.containsAttribute("updateUser")) {
            model.addAttribute("updateUser",
                    new UpdateUser(current.getFirstName(), current.getLastName(), current.getPhone()));
        }
        if (!model.containsAttribute("newPassword")) {
            model.addAttribute("newPassword", new NewPassword());
        }
        return "profile";
    }

    @PostMapping
    public String updateProfile(@ModelAttribute("updateUser") UpdateUser updateUser,
                                 RedirectAttributes redirectAttributes) {
        userService.updateCurrentUser(updateUser);
        redirectAttributes.addFlashAttribute("infoMessage", "Профиль обновлён");
        return "redirect:/app/profile";
    }

    @PostMapping("/password")
    public String changePassword(@ModelAttribute("newPassword") NewPassword newPassword,
                                  RedirectAttributes redirectAttributes) {
        try {
            userService.setPassword(newPassword);
            redirectAttributes.addFlashAttribute("infoMessage", "Пароль изменён");
        } catch (IncorrectPasswordException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/app/profile";
    }

    @PostMapping("/avatar")
    public String updateAvatar(@RequestParam("image") MultipartFile image,
                                RedirectAttributes redirectAttributes) {
        userService.updateCurrentUserImage(image);
        redirectAttributes.addFlashAttribute("infoMessage", "Аватар обновлён");
        return "redirect:/app/profile";
    }
}
