package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Сервис хранения и чтения картинок (объявлений и аватаров пользователей)
 * на файловой системе сервера.
 */
public interface ImageService {

    /**
     * Сохраняет файл картинки на диск и возвращает относительный путь к нему
     * (этот путь записывается в поле {@code image} сущности).
     *
     * @param file      загруженный файл
     * @param prefix    префикс имени файла (например, "ad" или "avatar") — для удобства отладки
     * @param entityId  идентификатор сущности, к которой относится картинка
     * @return относительный путь вида {@code /images/ad_3.png}
     */
    String saveImage(MultipartFile file, String prefix, Long entityId);

    /**
     * Читает байты картинки по относительному пути, ранее возвращённому {@link #saveImage}.
     *
     * @param relativePath относительный путь к файлу
     * @return байты файла
     */
    byte[] readImage(String relativePath);

    /**
     * Удаляет файл картинки с диска, если он существует.
     *
     * @param relativePath относительный путь к файлу
     */
    void deleteImage(String relativePath);
}
