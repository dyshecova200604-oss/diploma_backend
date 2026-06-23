package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;

/**
 * Преобразует {@link AdEntity} в DTO ({@link Ad}, {@link ExtendedAd}) и обратно.
 */
@Component
public class AdMapper {

    /**
     * Короткое представление объявления — для списков и для ответа на создание/редактирование.
     *
     * @param entity сущность объявления
     * @return DTO {@link Ad}
     */
    public Ad toDto(AdEntity entity) {
        Ad dto = new Ad();
        dto.setAuthor(entity.getAuthor().getId().intValue());
        dto.setImage(entity.getImage());
        dto.setPk(entity.getId().intValue());
        dto.setPrice(entity.getPrice());
        dto.setTitle(entity.getTitle());
        return dto;
    }

    /**
     * Расширенное представление объявления вместе с данными автора —
     * используется в ответе {@code GET /ads/{id}}.
     *
     * @param entity сущность объявления
     * @return DTO {@link ExtendedAd}
     */
    public ExtendedAd toExtendedDto(AdEntity entity) {
        ExtendedAd dto = new ExtendedAd();
        dto.setPk(entity.getId().intValue());
        dto.setAuthorFirstName(entity.getAuthor().getFirstName());
        dto.setAuthorLastName(entity.getAuthor().getLastName());
        dto.setDescription(entity.getDescription());
        dto.setEmail(entity.getAuthor().getEmail());
        dto.setImage(entity.getImage());
        dto.setPhone(entity.getAuthor().getPhone());
        dto.setPrice(entity.getPrice());
        dto.setTitle(entity.getTitle());
        return dto;
    }

    /**
     * Создаёт новую сущность объявления из данных запроса создания.
     * Автор и картинка проставляются сервисным слоем отдельно.
     *
     * @param dto данные нового объявления
     * @return новая (несохранённая) сущность объявления
     */
    public AdEntity toEntity(CreateOrUpdateAd dto) {
        AdEntity entity = new AdEntity();
        entity.setTitle(dto.getTitle());
        entity.setPrice(dto.getPrice());
        entity.setDescription(dto.getDescription());
        return entity;
    }

    /**
     * Применяет данные из {@link CreateOrUpdateAd} к существующей сущности объявления.
     *
     * @param entity сущность, которую нужно обновить
     * @param dto    новые значения полей
     */
    public void updateEntity(AdEntity entity, CreateOrUpdateAd dto) {
        entity.setTitle(dto.getTitle());
        entity.setPrice(dto.getPrice());
        entity.setDescription(dto.getDescription());
    }
}
