package ru.skypro.homework.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.service.CommentService;

/**
 * Обработка форм добавления, редактирования и удаления комментариев со страницы
 * карточки объявления. Все методы доступны только авторизованным пользователям
 * (это обеспечивается правилами в {@code SecurityConfig}); владение конкретным
 * комментарием дополнительно проверяет сервисный слой.
 */
@Controller
@RequestMapping("/app/ads/{adId}/comments")
@RequiredArgsConstructor
public class WebCommentController {

    private final CommentService commentService;

    @PostMapping
    public String addComment(@PathVariable Long adId, @RequestParam("text") String text,
                              RedirectAttributes redirectAttributes) {
        commentService.addComment(adId, new CreateOrUpdateComment(text));
        return "redirect:/app/ads/" + adId;
    }

    @PostMapping("/{commentId}/edit")
    public String editComment(@PathVariable Long adId, @PathVariable Long commentId,
                               @RequestParam("text") String text,
                               RedirectAttributes redirectAttributes) {
        try {
            commentService.updateComment(adId, commentId, new CreateOrUpdateComment(text));
        } catch (ForbiddenAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/app/ads/" + adId;
    }

    @PostMapping("/{commentId}/delete")
    public String deleteComment(@PathVariable Long adId, @PathVariable Long commentId,
                                 RedirectAttributes redirectAttributes) {
        try {
            commentService.deleteComment(adId, commentId);
        } catch (ForbiddenAccessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/app/ads/" + adId;
    }
}
