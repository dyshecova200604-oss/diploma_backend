package ru.skypro.homework.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Тело запроса {@code POST /users/set_password} — смена пароля.
 * Соответствует схеме {@code NewPassword} в OpenAPI-спецификации.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewPassword {

    @NotNull
    @Size(min = 8, max = 16)
    private String currentPassword;

    @NotNull
    @Size(min = 8, max = 16)
    private String newPassword;
}
