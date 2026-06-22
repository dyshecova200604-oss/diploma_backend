package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.AdNotFoundException;
import ru.skypro.homework.exception.CommentNotFoundException;
import ru.skypro.homework.exception.ForbiddenAccessException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.service.CommentService;
import ru.skypro.homework.service.CurrentUserProvider;

import java.util.List;

/**
 * Реализация {@link CommentService}: получение списка комментариев к объявлению,
 * создание, редактирование и удаление комментария.
 * <p>
 * Проверка прав владельца/администратора выполняется здесь же, через
 * {@link CurrentUserProvider#isOwnerOrAdmin(Long)}.
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional(readOnly = true)
    public Comments getComments(Long adId) {
        AdEntity ad = findAdOrThrow(adId);
        List<Comment> comments = commentRepository.findAllByAd(ad).stream()
                .map(commentMapper::toDto)
                .toList();
        Comments dto = new Comments();
        dto.setCount(comments.size());
        dto.setResults(comments);
        return dto;
    }

    @Override
    @Transactional
    public Comment addComment(Long adId, CreateOrUpdateComment dto) {
        AdEntity ad = findAdOrThrow(adId);
        UserEntity author = currentUserProvider.getCurrentUser();

        CommentEntity entity = commentMapper.toEntity(dto);
        entity.setAd(ad);
        entity.setAuthor(author);
        entity.setCreatedAt(System.currentTimeMillis());

        CommentEntity saved = commentRepository.save(entity);
        return commentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public Comment updateComment(Long adId, Long commentId, CreateOrUpdateComment dto) {
        CommentEntity entity = findCommentInAdOrThrow(adId, commentId);
        checkOwnerOrAdmin(entity.getAuthor().getId());
        commentMapper.updateEntity(entity, dto);
        CommentEntity saved = commentRepository.save(entity);
        return commentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteComment(Long adId, Long commentId) {
        CommentEntity entity = findCommentInAdOrThrow(adId, commentId);
        checkOwnerOrAdmin(entity.getAuthor().getId());
        commentRepository.delete(entity);
    }

    private AdEntity findAdOrThrow(Long adId) {
        return adRepository.findById(adId).orElseThrow(() -> new AdNotFoundException(adId));
    }

    private CommentEntity findCommentInAdOrThrow(Long adId, Long commentId) {
        // убеждаемся, что объявление существует
        findAdOrThrow(adId);
        CommentEntity entity = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));
        if (!entity.getAd().getId().equals(adId)) {
            throw new CommentNotFoundException(commentId);
        }
        return entity;
    }

    private void checkOwnerOrAdmin(Long authorId) {
        if (!currentUserProvider.isOwnerOrAdmin(authorId)) {
            throw new ForbiddenAccessException();
        }
    }
}
