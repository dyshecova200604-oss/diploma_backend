package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

/**
 * Сервис работы с объявлениями: получение, создание, редактирование, удаление.
 */
public interface AdService {

    /**
     * Возвращает все объявления в системе. Доступно без авторизации.
     *
     * @return обёртка со списком объявлений и их количеством
     */
    Ads getAllAds();

    /**
     * Возвращает только объявления текущего авторизованного пользователя.
     * Чужие объявления в этот список никогда не попадают.
     *
     * @return обёртка со списком объявлений текущего пользователя
     */
    Ads getMyAds();

    /**
     * Возвращает расширенную информацию об одном объявлении. Доступно без авторизации.
     *
     * @param id идентификатор объявления
     * @return DTO {@link ExtendedAd}
     * @throws ru.skypro.homework.exception.AdNotFoundException если объявление не найдено
     */
    ExtendedAd getAdById(Long id);

    /**
     * Создаёт новое объявление от имени текущего авторизованного пользователя.
     *
     * @param dto   данные нового объявления
     * @param image файл картинки объявления
     * @return DTO созданного объявления
     */
    Ad createAd(CreateOrUpdateAd dto, MultipartFile image);

    /**
     * Редактирует объявление. Доступно автору объявления либо администратору.
     *
     * @param id  идентификатор объявления
     * @param dto новые данные объявления
     * @return DTO обновлённого объявления
     * @throws ru.skypro.homework.exception.AdNotFoundException     если объявление не найдено
     * @throws ru.skypro.homework.exception.ForbiddenAccessException если текущий пользователь не автор и не админ
     */
    Ad updateAd(Long id, CreateOrUpdateAd dto);

    /**
     * Удаляет объявление. Доступно автору объявления либо администратору.
     *
     * @param id идентификатор объявления
     */
    void deleteAd(Long id);

    /**
     * Обновляет картинку объявления. Доступно автору объявления либо администратору.
     *
     * @param id    идентификатор объявления
     * @param image файл новой картинки
     */
    void updateAdImage(Long id, MultipartFile image);
}
