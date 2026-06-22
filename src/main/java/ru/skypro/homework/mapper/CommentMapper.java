package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.CommentEntity;

/**
 * Преобразует {@link CommentEntity} в DTO ({@link Comment}) и обратно.
 */
@Component
public class CommentMapper {

    /**
     * Преобразует сущность комментария в DTO, отдаваемый клиенту.
     *
     * @param entity сущность комментария
     * @return DTO {@link Comment}
     */
    public Comment toDto(CommentEntity entity) {
        Comment dto = new Comment();
        dto.setAuthor(entity.getAuthor().getId().intValue());
        dto.setAuthorImage(entity.getAuthor().getImage());
        dto.setAuthorFirstName(entity.getAuthor().getFirstName());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setPk(entity.getId().intValue());
        dto.setText(entity.getText());
        return dto;
    }

    /**
     * Создаёт новую сущность комментария из текста запроса.
     * Автор, объявление и время создания проставляются сервисным слоем.
     *
     * @param dto данные нового комментария
     * @return новая (несохранённая) сущность комментария
     */
    public CommentEntity toEntity(CreateOrUpdateComment dto) {
        CommentEntity entity = new CommentEntity();
        entity.setText(dto.getText());
        return entity;
    }

    /**
     * Применяет новый текст к существующей сущности комментария.
     *
     * @param entity сущность, которую нужно обновить
     * @param dto    новые значения полей
     */
    public void updateEntity(CommentEntity entity, CreateOrUpdateComment dto) {
        entity.setText(dto.getText());
    }
}
