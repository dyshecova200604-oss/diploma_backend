package ru.skypro.homework.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тело запроса {@code POST /ads/{id}/comments} и {@code PATCH /ads/{id}/comments/{commentId}}.
 * Соответствует схеме {@code CreateOrUpdateComment} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrUpdateComment {

    @NotNull
    @Size(min = 8, max = 64)
    private String text;
}
