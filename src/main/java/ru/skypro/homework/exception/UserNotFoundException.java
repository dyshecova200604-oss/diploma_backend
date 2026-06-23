package ru.skypro.homework.exception;

/**
 * Бросается, если пользователь с запрошенным email/id не найден.
 * Обрабатывается в {@link GlobalExceptionHandler} и преображается в HTTP 404.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String email) {
        super("Пользователь " + email + " не найден");
    }
}
