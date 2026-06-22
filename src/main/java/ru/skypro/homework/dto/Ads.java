package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Ответ {@code GET /ads} и {@code GET /ads/me} — список объявлений с количеством.
 * Соответствует схеме {@code Ads} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ads {

    private Integer count;

    private List<Ad> results;

    public Map<Object, Object> getResults() {
    }
}
