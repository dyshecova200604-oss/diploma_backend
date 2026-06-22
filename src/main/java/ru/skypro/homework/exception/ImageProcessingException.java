package ru.skypro.homework.exception;

/**
 * Бросается при ошибке чтения/записи файла картинки на диск.
 * Обрабатывается в {@link GlobalExceptionHandler} и преображается в HTTP 500.
 */

public class ImageProcessingException extends RuntimeException {
    public ImageProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
