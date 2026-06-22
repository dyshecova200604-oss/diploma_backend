package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.IncorrectPasswordException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.CurrentUserProvider;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

/**
 * Реализация {@link UserService}: получение и обновление профиля текущего
 * пользователя, смена пароля, загрузка аватара.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;
    private final ImageService imageService;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, CurrentUserProvider currentUserProvider, ImageService imageService) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
        this.imageService = imageService;
    }

    @Override
    public User getCurrentUser() {
        return userMapper.toDto(currentUserProvider.getCurrentUser());
    }

    @Override
    @Transactional
    public UpdateUser updateCurrentUser(UpdateUser updateUser) {
        UserEntity entity = currentUserProvider.getCurrentUser();
        userMapper.updateEntity(entity, updateUser);
        userRepository.save(entity);
        return updateUser;
    }

    @Override
    @Transactional
    public void setPassword(NewPassword newPassword) {
        UserEntity entity = currentUserProvider.getCurrentUser();
        if (!passwordEncoder.matches(newPassword.getCurrentPassword(), entity.getPassword())) {
            throw new IncorrectPasswordException();
        }
        entity.setPassword(passwordEncoder.encode(newPassword.getNewPassword()));
        userRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateCurrentUserImage(MultipartFile image) {
        UserEntity entity = currentUserProvider.getCurrentUser();
        String oldImage = entity.getImage();
        String newImagePath = imageService.saveImage(image, "avatar", entity.getId());
        entity.setImage(newImagePath);
        userRepository.save(entity);
        imageService.deleteImage(oldImage);
    }
}
