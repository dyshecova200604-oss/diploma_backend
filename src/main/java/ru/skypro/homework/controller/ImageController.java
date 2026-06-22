package ru.skypro.homework.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.service.ImageService;

/**
 * Контроллер отдачи файлов картинок (объявлений и аватаров пользователей),
 * сохранённых сервисом {@link ImageService} на диске.
 * <p>
 * Путь {@code /images/**} объявлен публичным в {@link ru.skypro.homework.config.SecurityConfig},
 * чтобы картинки можно было показать в браузере без авторизации (например, через тег {@code <img src=...>}).
 */
@RestController
@RequiredArgsConstructor
@CrossOrigin(value = {"http://localhost:3000", "http://localhost:3001"})
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    /**
     * Возвращает байты картинки по её имени файла.
     *
     * @param fileName имя файла картинки (та часть пути, что хранится в поле {@code image})
     * @return байты картинки с заголовком {@code Content-Type: image/*}
     */
    @GetMapping("/images/{fileName}")
    public ResponseEntity<byte[]> getImage(@PathVariable String fileName) {
        byte[] bytes = imageService.readImage("/images/" + fileName);
        MediaType mediaType = guessMediaType(fileName);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .body(bytes);
    }

    private MediaType guessMediaType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (lower.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        }
        return MediaType.IMAGE_JPEG;
    }
}
