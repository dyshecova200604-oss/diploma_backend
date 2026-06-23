package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * Ответ {@code GET /ads} и {@code GET /ads/me} — список объявлений с количеством.
 * Соответствует схеме {@code Ads} в OpenAPI-спецификации.
 */
@Data
@AllArgsConstructor
public class Ads {

    private Integer count;

    private List<Ad> results;
}
