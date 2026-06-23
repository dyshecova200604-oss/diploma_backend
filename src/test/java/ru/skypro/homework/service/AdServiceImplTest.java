package ru.skypro.homework.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.AdNotFoundException;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.service.impl.AdServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Тесты сервиса объявлений: {@link AdServiceImpl}.
 * Главный фокус — корректная работа системы доступов (владелец / администратор)
 * и то, что в "моих объявлениях" не отображаются чужие объявления.
 */
@ExtendWith(MockitoExtension.class)
class AdServiceImplTest {

    @Mock
    private AdRepository adRepository;
    @Mock
    private AdMapper adMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @Mock
    private ImageService imageService;

    @InjectMocks
    private AdServiceImpl adService;

    private UserEntity owner;
    private UserEntity stranger;
    private AdEntity ad;

    @BeforeEach
    void setUp() {
        owner = UserEntity.builder().id(1L).email("owner@board.ru").role(Role.USER).build();
        stranger = UserEntity.builder().id(2L).email("stranger@board.ru").role(Role.USER).build();
        ad = AdEntity.builder().id(10L).title("Велосипед").price(5000)
                .description("Почти новый горный велосипед").author(owner).build();
    }

    @Test
    void updateAd_shouldSucceed_whenCurrentUserIsOwner() {
        CreateOrUpdateAd dto = new CreateOrUpdateAd("Новый велик", 6000, "Описание подлиннее восемь");
        when(adRepository.findById(10L)).thenReturn(Optional.of(ad));
        when(currentUserProvider.isOwnerOrAdmin(1L)).thenReturn(true);
        when(adRepository.save(any())).thenReturn(ad);
        when(adMapper.toDto(ad)).thenReturn(new Ad(1, null, 10, 6000, "Новый велик"));

        Ad result = adService.updateAd(10L, dto);

        assertEquals("Новый велик", result.getTitle());
        verify(adMapper).updateEntity(ad, dto);
    }

    @Test
    void updateAd_shouldThrowForbidden_whenCurrentUserIsNeitherOwnerNorAdmin() {
        CreateOrUpdateAd dto = new CreateOrUpdateAd("Чужой велик", 1000, "Пробуем чужое объявление поменять");
        when(adRepository.findById(10L)).thenReturn(Optional.of(ad));
        when(currentUserProvider.isOwnerOrAdmin(1L)).thenReturn(false);

        assertThrows(ForbiddenAccessException.class, () -> adService.updateAd(10L, dto));
        verify(adRepository, never()).save(any());
    }

    @Test
    void deleteAd_shouldThrowNotFound_whenAdDoesNotExist() {
        when(adRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AdNotFoundException.class, () -> adService.deleteAd(999L));
    }

    @Test
    void getMyAds_shouldReturnOnlyCurrentUserAds() {
        when(currentUserProvider.getCurrentUser()).thenReturn(owner);
        when(adRepository.findAllByAuthor(owner)).thenReturn(List.of(ad));
        when(adMapper.toDto(ad)).thenReturn(new Ad(1, null, 10, 5000, "Велосипед"));

        Ads result = adService.getMyAds();

        assertEquals(1, result.getCount());
        assertEquals(1, result.getResults().get(0).getAuthor());
        verify(adRepository, never()).findAllByAuthor(stranger);
    }
}
