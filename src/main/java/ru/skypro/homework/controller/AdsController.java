package ru.skypro.homework.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.service.AdService;

/**
 * Контроллер работы с объявлениями. Соответствует тегу "Объявления"
 * в OpenAPI-спецификации.
 * <p>
 * Просмотр списка объявлений и одного объявления доступен без авторизации.
 * Создание, редактирование, удаление и загрузка картинки доступны только
 * авторизованным пользователям (с проверкой владения ресурсом в сервисном слое).
 */
@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
@CrossOrigin(value = {"http://localhost:3000", "http://localhost:3001"})
public class AdsController {

    private final AdService adService;

    public AdsController(AdService adService) {
        this.adService = adService;
    }

    /**
     * Возвращает список всех объявлений. Доступно без авторизации.
     *
     * @return обёртка со списком объявлений
     */
    @GetMapping
    public ResponseEntity<Ads> getAllAds() {
        return ResponseEntity.ok(adService.getAllAds());
    }

    /**
     * Создаёт новое объявление от имени текущего авторизованного пользователя.
     *
     * @param properties данные объявления (JSON-часть multipart-запроса)
     * @param image      картинка объявления (файловая часть multipart-запроса)
     * @return созданное объявление, статус 201 Created
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ad> addAd(@RequestPart("properties") @Valid CreateOrUpdateAd properties,
                                     @RequestPart("image") MultipartFile image) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adService.createAd(properties, image));
    }

    /**
     * Возвращает объявления текущего авторизованного пользователя. Чужие
     * объявления в этот список не попадают.
     *
     * @return обёртка со списком объявлений текущего пользователя
     */
    @GetMapping("/me")
    public ResponseEntity<Ads> getAdsMe() {
        return ResponseEntity.ok(adService.getMyAds());
    }

    /**
     * Возвращает расширенную информацию об объявлении. Доступно без авторизации.
     *
     * @param id идентификатор объявления
     * @return DTO {@link ExtendedAd}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAd> getAds(@PathVariable Long id) {
        return ResponseEntity.ok(adService.getAdById(id));
    }

    /**
     * Удаляет объявление. Доступно автору объявления либо администратору.
     *
     * @param id идентификатор объявления
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeAd(@PathVariable Long id) {
        adService.deleteAd(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Редактирует объявление. Доступно автору объявления либо администратору.
     *
     * @param id         идентификатор объявления
     * @param properties новые данные объявления
     * @return обновлённый DTO {@link Ad}
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Ad> updateAds(@PathVariable Long id, @Valid @RequestBody CreateOrUpdateAd properties) {
        return ResponseEntity.ok(adService.updateAd(id, properties));
    }

    /**
     * Обновляет картинку объявления. Доступно автору объявления либо администратору.
     *
     * @param id    идентификатор объявления
     * @param image новая картинка
     * @return 200 OK при успехе
     */
    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateImage(@PathVariable Long id, @RequestParam("image") MultipartFile image) {
        adService.updateAdImage(id, image);
        return ResponseEntity.ok().build();
    }
}
