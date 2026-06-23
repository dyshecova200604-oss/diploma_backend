package ru.skypro.homework.mapper;

import org.springframework.stereotype.Component;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;

/**
 * Преобразует {@link UserEntity} в DTO ({@link User}) и обратно.
 */
@Component
public class UserMapper {

    /**
     * Преобразует сущность пользователя в DTO {@link User}, отдаваемый клиенту.
     * Пароль (хэш) в DTO никогда не попадает.
     *
     * @param entity сущность пользователя
     * @return DTO с публичными данными пользователя
     */
    public User toDto(UserEntity entity) {
        User dto = new User();
        dto.setId(entity.getId() == null ? null : entity.getId().intValue());
        dto.setEmail(entity.getEmail());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setPhone(entity.getPhone());
        dto.setRole(entity.getRole() == Role.ADMIN
                ? ru.skypro.homework.dto.Role.ADMIN
                : ru.skypro.homework.dto.Role.USER);
        dto.setImage(entity.getImage());
        return dto;
    }

    /**
     * Создаёт новую сущность пользователя из данных регистрации.
     * Пароль на этом этапе ещё не хэширован — хэширование выполняет сервисный слой.
     *
     * @param register DTO с данными регистрации
     * @return новая (несохранённая) сущность пользователя
     */
    public UserEntity toEntity(Register register) {
        UserEntity entity = new UserEntity();
        entity.setEmail(register.getUsername());
        entity.setPassword(register.getPassword());
        entity.setFirstName(register.getFirstName());
        entity.setLastName(register.getLastName());
        entity.setPhone(register.getPhone());
        entity.setRole(register.getRole() == ru.skypro.homework.dto.Role.ADMIN ? Role.ADMIN : Role.USER);
        return entity;
    }

    /**
     * Применяет данные из {@link UpdateUser} к существующей сущности пользователя
     * (изменяемые поля: имя, фамилия, телефон).
     *
     * @param entity     сущность, которую нужно обновить
     * @param updateUser новые значения полей
     */
    public void updateEntity(UserEntity entity, UpdateUser updateUser) {
        entity.setFirstName(updateUser.getFirstName());
        entity.setLastName(updateUser.getLastName());
        entity.setPhone(updateUser.getPhone());
    }
}
