package ru.skypro.homework.exception;

/**
 * Бросается, если комментарий с запрошенным идентификатором не найден.
 * Обрабатывается в {@link GlobalExceptionHandler} и преображается в HTTP 404.
 */

public class CommentNotFoundException extends RuntimeException {
    public CommentNotFoundException(Long id) {
        super("Комментарий с id = " + id + " не найден");
    }
}
