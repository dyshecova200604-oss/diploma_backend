package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Ответ {@code GET /ads/{id}/comments} — список комментариев к объявлению.
 * Соответствует схеме {@code Comments} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comments {

    private Integer count;

    private List<Comment> results;
}
