package ru.skypro.homework.service;

import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

/**
 * Сервис работы с комментариями к объявлениям: получение, создание, редактирование, удаление.
 */
public interface CommentService {

    /**
     * Возвращает все комментарии к объявлению.
     *
     * @param adId идентификатор объявления
     * @return обёртка со списком комментариев
     */
    Comments getComments(Long adId);

    /**
     * Создаёт новый комментарий от имени текущего авторизованного пользователя.
     *
     * @param adId идентификатор объявления
     * @param dto  текст комментария
     * @return DTO созданного комментария
     */
    Comment addComment(Long adId, CreateOrUpdateComment dto);

    /**
     * Редактирует комментарий. Доступно автору комментария либо администратору.
     *
     * @param adId      идентификатор объявления
     * @param commentId идентификатор комментария
     * @param dto       новый текст комментария
     * @return DTO обновлённого комментария
     */
    Comment updateComment(Long adId, Long commentId, CreateOrUpdateComment dto);

    /**
     * Удаляет комментарий. Доступно автору комментария либо администратору.
     *
     * @param adId      идентификатор объявления
     * @param commentId идентификатор комментария
     */
    void deleteComment(Long adId, Long commentId);
}
