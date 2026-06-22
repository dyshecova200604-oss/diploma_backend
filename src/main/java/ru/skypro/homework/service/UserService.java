package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;

/**
 * Сервис работы с профилем текущего авторизованного пользователя.
 */
public interface UserService {

    /**
     * Возвращает профиль текущего авторизованного пользователя.
     *
     * @return DTO {@link User}
     */
    User getCurrentUser();

    /**
     * Обновляет имя, фамилию и телефон текущего пользователя.
     *
     * @param updateUser новые значения полей
     * @return DTO с обновлёнными данными
     */
    UpdateUser updateCurrentUser(UpdateUser updateUser);

    /**
     * Меняет пароль текущего пользователя.
     *
     * @param newPassword DTO с текущим и новым паролем
     * @throws ru.skypro.homework.exception.IncorrectPasswordException если текущий пароль неверен
     */
    void setPassword(NewPassword newPassword);

    /**
     * Обновляет аватар текущего пользователя.
     *
     * @param image файл новой картинки
     */
    void updateCurrentUserImage(MultipartFile image);
}
