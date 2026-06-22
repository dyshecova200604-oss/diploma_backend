package ru.skypro.homework.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.exception.ImageProcessingException;
import ru.skypro.homework.service.ImageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Хранит и читает картинки объявлений и аватаров пользователей на локальной
 * файловой системе сервера (каталог настраивается свойством {@code app.images.dir}).
 * <p>
 * В DTO записывается не сам файл, а относительный веб-путь вида
 * {@code /images/ad_12_<uuid>.png}, по которому файл затем отдаётся через
 * {@code GET /images/{fileName}}.
 */
@Service
@Slf4j
public class ImageServiceImpl implements ImageService {

    private final Path imagesDir;
    private static final String URL_PREFIX = "/images/";

    public ImageServiceImpl(@Value("${app.images.dir:./images}") String imagesDir) {
        this.imagesDir = Paths.get(imagesDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.imagesDir);
        } catch (IOException e) {
            throw new ImageProcessingException("Не удалось создать каталог для картинок", e);
        }
    }

    @Override
    public String saveImage(MultipartFile file, String prefix, Long entityId) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
            String fileName = prefix + "_" + entityId + "_" + UUID.randomUUID()
                    + (extension != null ? "." + extension : "");
            Path target = imagesDir.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return URL_PREFIX + fileName;
        } catch (IOException e) {
            throw new ImageProcessingException("Не удалось сохранить картинку", e);
        }
    }

    @Override
    public byte[] readImage(String relativePath) {
        try {
            String fileName = relativePath.substring(relativePath.lastIndexOf('/') + 1);
            Path filePath = imagesDir.resolve(fileName);
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new ImageProcessingException("Не удалось прочитать картинку " + relativePath, e);
        }
    }

    @Override
    public void deleteImage(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return;
        }
        try {
            String fileName = relativePath.substring(relativePath.lastIndexOf('/') + 1);
            Files.deleteIfExists(imagesDir.resolve(fileName));
        } catch (IOException e) {
            log.warn("Не удалось удалить картинку {}: {}", relativePath, e.getMessage());
        }
    }
}
