package ru.skypro.homework.exception;

/**
 * Бросается при смене пароля, если переданный текущий пароль не совпадает
 * с паролем пользователя в базе. Обрабатывается в {@link GlobalExceptionHandler}
 * и преображается в HTTP 403.
 */

public class IncorrectPasswordException extends RuntimeException {
    public IncorrectPasswordException() {
        super("Текущий пароль указан неверно");
    }
}
