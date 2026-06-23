package ru.skypro.homework.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ответ {@code GET /users/me} — полная информация о текущем пользователе.
 * Соответствует схеме {@code User} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Integer id;

    private String email;

    private String firstName;

    private String lastName;

    private String phone;

    private Role role;

    /**
     * Ссылка на картинку-аватар пользователя (может быть {@code null}).
     */
    private String image;
}
