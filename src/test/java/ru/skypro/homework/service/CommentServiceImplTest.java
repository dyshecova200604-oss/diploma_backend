package ru.skypro.homework.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.CommentNotFoundException;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.service.impl.CommentServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Тесты сервиса комментариев: {@link CommentServiceImpl}.
 * Главный фокус — нельзя редактировать/удалять чужой комментарий, не будучи администратором.
 */
@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private AdRepository adRepository;
    @Mock
    private CommentMapper commentMapper;
    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private CommentServiceImpl commentService;

    private AdEntity ad;
    private UserEntity author;
    private CommentEntity comment;

    @BeforeEach
    void setUp() {
        author = UserEntity.builder().id(1L).email("author@board.ru").role(Role.USER).build();
        ad = AdEntity.builder().id(100L).title("Диван").price(2000).description("Удобный диван").build();
        comment = CommentEntity.builder().id(5L).text("Хороший диван!").createdAt(123L)
                .author(author).ad(ad).build();
    }

    @Test
    void deleteComment_shouldThrowForbidden_whenNotOwnerNorAdmin() {
        when(adRepository.findById(100L)).thenReturn(Optional.of(ad));
        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));
        when(currentUserProvider.isOwnerOrAdmin(1L)).thenReturn(false);

        assertThrows(ForbiddenAccessException.class, () -> commentService.deleteComment(100L, 5L));
        verify(commentRepository, never()).delete(any());
    }

    @Test
    void updateComment_shouldThrowNotFound_whenCommentBelongsToAnotherAd() {
        AdEntity otherAd = AdEntity.builder().id(200L).build();
        comment.setAd(otherAd);
        when(adRepository.findById(100L)).thenReturn(Optional.of(ad));
        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        CreateOrUpdateComment dto = new CreateOrUpdateComment("Новый текст комментария");
        assertThrows(CommentNotFoundException.class, () -> commentService.updateComment(100L, 5L, dto));
    }
}
