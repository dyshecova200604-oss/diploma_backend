package ru.skypro.homework.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.service.CommentService;

/**
 * Контроллер работы с комментариями к объявлениям. Соответствует тегу
 * "Комментарии" в OpenAPI-спецификации.
 * <p>
 * Все методы доступны только авторизованным пользователям; редактировать
 * и удалять комментарий может только его автор либо администратор.
 */
@RestController
@RequestMapping("/ads/{adId}/comments")
@RequiredArgsConstructor
@CrossOrigin(value = {"http://localhost:3000", "http://localhost:3001"})
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * Возвращает список комментариев к объявлению.
     *
     * @param adId идентификатор объявления
     * @return обёртка со списком комментариев
     */
    @GetMapping
    public ResponseEntity<Comments> getComments(@PathVariable Long adId) {
        return ResponseEntity.ok(commentService.getComments(adId));
    }

    /**
     * Добавляет комментарий к объявлению от имени текущего пользователя.
     *
     * @param adId идентификатор объявления
     * @param dto  текст комментария
     * @return созданный DTO {@link Comment}
     */
    @PostMapping
    public ResponseEntity<Comment> addComment(@PathVariable Long adId,
                                               @Valid @RequestBody CreateOrUpdateComment dto) {
        return ResponseEntity.ok(commentService.addComment(adId, dto));
    }

    /**
     * Удаляет комментарий. Доступно автору комментария либо администратору.
     *
     * @param adId      идентификатор объявления
     * @param commentId идентификатор комментария
     * @return 204 No Content
     */
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long adId, @PathVariable Long commentId) {
        commentService.deleteComment(adId, commentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Редактирует комментарий. Доступно автору комментария либо администратору.
     *
     * @param adId      идентификатор объявления
     * @param commentId идентификатор комментария
     * @param dto       новый текст комментария
     * @return обновлённый DTO {@link Comment}
     */
    @PatchMapping("/{commentId}")
    public ResponseEntity<Comment> updateComment(@PathVariable Long adId, @PathVariable Long commentId,
                                                  @Valid @RequestBody CreateOrUpdateComment dto) {
        return ResponseEntity.ok(commentService.updateComment(adId, commentId, dto));
    }
}
