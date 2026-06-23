package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Представление комментария к объявлению. Соответствует схеме {@code Comment}
 * в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    /**
     * Идентификатор автора комментария.
     */
    private Integer author;

    /**
     * Ссылка на аватар автора комментария.
     */
    private String authorImage;

    private String authorFirstName;

    /**
     * Дата и время создания комментария в миллисекундах от эпохи (epoch millis).
     */
    private Long createdAt;

    /**
     * Идентификатор комментария (primary key).
     */
    private Integer pk;

    private String text;
}
