package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;

import java.util.List;

/**
 * Репозиторий для доступа к комментариям. Запросы строятся через
 * именование методов Spring Data — без нативных запросов и JPQL.
 */
public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    List<CommentEntity> findAllByAd(AdEntity ad);
}
