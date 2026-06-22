package ru.skypro.homework.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тело запроса {@code POST /ads} и {@code PATCH /ads/{id}} — создание/редактирование объявления.
 * Соответствует схеме {@code CreateOrUpdateAd} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrUpdateAd {

    @NotNull
    @Size(min = 4, max = 32)
    private String title;

    @NotNull
    @Min(0)
    @Max(10_000_000)
    private Integer price;

    @NotNull
    @Size(min = 8, max = 64)
    private String description;
}
