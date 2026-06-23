package ru.skypro.homework.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.UserNotFoundException;
import ru.skypro.homework.repository.UserRepository;

import java.util.Optional;

/**
 * Вспомогательный компонент для получения сущности текущего авторизованного
 * пользователя и проверки его прав на изменение чужих ресурсов.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final UserRepository userRepository;

    /**
     * Возвращает сущность текущего авторизованного пользователя
     * (логин извлекается из {@link SecurityContextHolder}).
     *
     * @return сущность пользователя
     * @throws UserNotFoundException если пользователь, чьим именем подписан запрос, не найден в БД
     */
    public UserEntity getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    /**
     * Возвращает {@code true}, если запрос выполнен авторизованным (не анонимным) пользователем.
     * Используется на веб-страницах Thymeleaf, доступных и без авторизации
     * (например, список объявлений), чтобы не пытаться искать "анонимного" пользователя в БД.
     *
     * @return {@code true}, если есть настоящая авторизация
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    /**
     * Безопасный для анонимного пользователя аналог {@link #getCurrentUser()}.
     *
     * @return {@link Optional} с сущностью пользователя, либо пустой {@link Optional},
     * если запрос анонимный
     */
    public Optional<UserEntity> getCurrentUserOrEmpty() {
        return isAuthenticated() ? Optional.of(getCurrentUser()) : Optional.empty();
    }

    /**
     * Проверяет, что текущий пользователь является владельцем ресурса
     * (совпадает по id с {@code ownerId}) либо администратором.
     * Для анонимного пользователя всегда возвращает {@code false}.
     *
     * @param ownerId идентификатор владельца ресурса (объявления или комментария)
     * @return {@code true}, если у текущего пользователя есть право редактировать/удалять ресурс
     */
    public boolean isOwnerOrAdmin(Long ownerId) {
        if (!isAuthenticated()) {
            return false;
        }
        UserEntity current = getCurrentUser();
        return current.getRole() == Role.ADMIN || current.getId().equals(ownerId);
    }
}
