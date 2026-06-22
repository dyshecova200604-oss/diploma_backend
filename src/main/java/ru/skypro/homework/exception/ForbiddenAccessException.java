package ru.skypro.homework.exception;

/**
 * Бросается, когда авторизованный пользователь пытается редактировать
 * или удалить чужое объявление/комментарий, не имея роли ADMIN.
 * Обрабатывается в {@link GlobalExceptionHandler} и преображается в HTTP 403.
 */

public class ForbiddenAccessException extends RuntimeException {
    public ForbiddenAccessException() {
        super("Недостаточно прав для выполнения операции");
    }
}
