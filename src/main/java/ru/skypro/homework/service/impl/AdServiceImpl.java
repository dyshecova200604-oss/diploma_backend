package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.AdNotFoundException;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.CurrentUserProvider;
import ru.skypro.homework.service.ImageService;

import java.util.List;

/**
 * Реализация {@link AdService}: получение списка/одного объявления,
 * создание, редактирование, удаление, обновление картинки.
 * <p>
 * Проверка прав владельца/администратора выполняется здесь же, на уровне
 * сервисного слоя, через {@link CurrentUserProvider#isOwnerOrAdmin(Long)}.
 */
@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final AdMapper adMapper;
    private final CurrentUserProvider currentUserProvider;
    private final ImageService imageService;

    @Override
    @Transactional(readOnly = true)
    public Ads getAllAds() {
        return toAdsDto(adRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Ads getMyAds() {
        UserEntity currentUser = currentUserProvider.getCurrentUser();
        return toAdsDto(adRepository.findAllByAuthor(currentUser));
    }

    @Override
    @Transactional(readOnly = true)
    public ExtendedAd getAdById(Long id) {
        AdEntity entity = findAdOrThrow(id);
        return adMapper.toExtendedDto(entity);
    }

    @Override
    @Transactional
    public Ad createAd(CreateOrUpdateAd dto, MultipartFile image) {
        UserEntity author = currentUserProvider.getCurrentUser();
        AdEntity entity = adMapper.toEntity(dto);
        entity.setAuthor(author);
        // сначала сохраняем, чтобы получить id объявления для имени файла картинки
        AdEntity saved = adRepository.save(entity);
        String imagePath = imageService.saveImage(image, "ad", saved.getId());
        saved.setImage(imagePath);
        saved = adRepository.save(saved);
        return adMapper.toDto(saved);
    }

    @Override
    @Transactional
    public Ad updateAd(Long id, CreateOrUpdateAd dto) {
        AdEntity entity = findAdOrThrow(id);
        checkOwnerOrAdmin(entity.getAuthor().getId());
        adMapper.updateEntity(entity, dto);
        AdEntity saved = adRepository.save(entity);
        return adMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteAd(Long id) {
        AdEntity entity = findAdOrThrow(id);
        checkOwnerOrAdmin(entity.getAuthor().getId());
        imageService.deleteImage(entity.getImage());
        adRepository.delete(entity);
    }

    @Override
    @Transactional
    public void updateAdImage(Long id, MultipartFile image) {
        AdEntity entity = findAdOrThrow(id);
        checkOwnerOrAdmin(entity.getAuthor().getId());
        String oldImage = entity.getImage();
        String newImagePath = imageService.saveImage(image, "ad", entity.getId());
        entity.setImage(newImagePath);
        adRepository.save(entity);
        imageService.deleteImage(oldImage);
    }

    private AdEntity findAdOrThrow(Long id) {
        return adRepository.findById(id).orElseThrow(() -> new AdNotFoundException(id));
    }

    private void checkOwnerOrAdmin(Long authorId) {
        if (!currentUserProvider.isOwnerOrAdmin(authorId)) {
            throw new ForbiddenAccessException();
        }
    }

    private Ads toAdsDto(List<AdEntity> entities) {
        List<Ad> ads = entities.stream().map(adMapper::toDto).toList();
        Ads dto = new Ads(entities.size(), ads);
        dto.setCount(ads.size());
        dto.setResults(ads);
        return dto;
    }
}
