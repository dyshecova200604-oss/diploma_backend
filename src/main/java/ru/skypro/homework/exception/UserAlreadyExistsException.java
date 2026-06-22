package ru.skypro.homework.exception;

/**
 * Бросается при попытке зарегистрировать пользователя с email,
 * который уже занят. Обрабатывается в {@link GlobalExceptionHandler}
 * и преображается в HTTP 400.
 */

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String email) {
        super("Пользователь с email " + email + " уже зарегистрирован");
    }
}
