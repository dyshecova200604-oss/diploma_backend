package ru.skypro.homework.service;

import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;

/**
 * Сервис регистрации и авторизации пользователей.
 */
public interface AuthService {

    /**
     * Проверяет переданные логин/пароль.
     *
     * @param login DTO с логином (email) и паролем
     * @return {@code true}, если пользователь с таким email существует и пароль верен
     */
    boolean login(Login login);

    /**
     * Регистрирует нового пользователя. Пароль сохраняется в виде BCrypt-хэша.
     *
     * @param register DTO с данными регистрации
     * @return {@code true}, если регистрация выполнена успешно, {@code false} — если email уже занят
     */
    boolean register(Register register);
}
