package ru.skypro.homework.exception;

/**
 * Бросается, если объявление с запрошенным идентификатором не найдено.
 * Обрабатывается в {@link GlobalExceptionHandler} и преображается в HTTP 404.
 */

public class AdNotFoundException extends RuntimeException {
    public AdNotFoundException(Long id) {
        super("Объявление с id = " + id + " не найдено");
    }
}
