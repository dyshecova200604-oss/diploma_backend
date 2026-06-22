package ru.skypro.homework.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.service.UserService;

/**
 * Контроллер работы с профилем текущего авторизованного пользователя.
 * Соответствует тегу "Пользователи" в OpenAPI-спецификации.
 * Все методы доступны только авторизованным пользователям.
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@CrossOrigin(value = {"http://localhost:3000", "http://localhost:3001"})
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Меняет пароль текущего пользователя.
     *
     * @param newPassword текущий и новый пароль
     * @return 200 OK при успехе; 403 Forbidden, если текущий пароль указан неверно
     */
    @PostMapping("/set_password")
    public ResponseEntity<Void> setPassword(@Valid @RequestBody NewPassword newPassword) {
        userService.setPassword(newPassword);
        return ResponseEntity.ok().build();
    }

    /**
     * Возвращает профиль текущего пользователя.
     *
     * @return DTO {@link User}
     */
    @GetMapping("/me")
    public ResponseEntity<User> getUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    /**
     * Обновляет имя, фамилию и телефон текущего пользователя.
     *
     * @param updateUser новые значения полей
     * @return обновлённый DTO {@link UpdateUser}
     */
    @PatchMapping("/me")
    public ResponseEntity<UpdateUser> updateUser(@Valid @RequestBody UpdateUser updateUser) {
        return ResponseEntity.ok(userService.updateCurrentUser(updateUser));
    }

    /**
     * Обновляет аватар текущего пользователя.
     *
     * @param image новая картинка
     * @return 200 OK при успехе
     */
    @PatchMapping(value = "/me/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateUserImage(@RequestParam("image") MultipartFile image) {
        userService.updateCurrentUserImage(image);
        return ResponseEntity.ok().build();
    }
}
