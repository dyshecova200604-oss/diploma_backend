package ru.skypro.homework.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.service.AuthService;

/**
 * Контроллер регистрации и авторизации пользователей.
 * Соответствует тегу "Авторизация" в OpenAPI-спецификации.
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin(value = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Авторизует пользователя по логину (email) и паролю.
     *
     * @param login DTO с логином и паролем
     * @return 200 OK, если логин/пароль верны; 401 Unauthorized — если нет
     */
    @PostMapping("/login")
    public ResponseEntity<Void> login(@Valid @RequestBody Login login) {
        boolean success = authService.login(login);
        return success ? ResponseEntity.ok().build() : ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    /**
     * Регистрирует нового пользователя.
     *
     * @param register DTO с данными регистрации
     * @return 201 Created при успехе; 400 Bad Request, если email уже занят
     */
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody Register register) {
        boolean success = authService.register(register);
        return success ? ResponseEntity.status(HttpStatus.CREATED).build()
                : ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}
