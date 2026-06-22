package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Короткое представление объявления — используется в списках ({@link Ads})
 * и как ответ на создание/редактирование объявления.
 * Соответствует схеме {@code Ad} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ad {

    /**
     * Идентификатор автора объявления.
     */
    private Integer author;

    /**
     * Ссылка на картинку объявления.
     */
    private String image;

    /**
     * Идентификатор объявления (primary key).
     */
    private Integer pk;

    private Integer price;

    private String title;
}
