package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;

import java.util.List;

/**
 * Репозиторий для доступа к объявлениям. Запросы строятся через
 * именование методов Spring Data — без нативных запросов и JPQL.
 */
public interface AdRepository extends JpaRepository<AdEntity, Long> {

    /**
     * Объявления конкретного автора — используется в {@code GET /ads/me},
     * чтобы пользователю никогда не показывались чужие объявления в его профиле.
     */
    List<AdEntity> findAllByAuthor(UserEntity author);
}
