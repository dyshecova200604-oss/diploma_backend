package ru.skypro.homework.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.skypro.homework.dto.Login;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.impl.AuthServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Тесты сервиса регистрации/авторизации: {@link AuthServiceImpl}.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private UserEntity existingUser;

    @BeforeEach
    void setUp() {
        existingUser = UserEntity.builder()
                .id(1L)
                .email("user@board.ru")
                .password("hashed-password")
                .firstName("Ivan")
                .lastName("Ivanov")
                .phone("+7(900)000-00-02")
                .role(Role.USER)
                .build();
    }

    @Test
    void login_shouldReturnTrue_whenPasswordMatches() {
        Login login = new Login("user@board.ru", "user1234");
        when(userRepository.findByEmail("user@board.ru")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("user1234", "hashed-password")).thenReturn(true);

        assertTrue(authService.login(login));
    }

    @Test
    void login_shouldReturnFalse_whenUserNotFound() {
        Login login = new Login("unknown@board.ru", "user1234");
        when(userRepository.findByEmail("unknown@board.ru")).thenReturn(Optional.empty());

        assertFalse(authService.login(login));
    }

    @Test
    void login_shouldReturnFalse_whenPasswordDoesNotMatch() {
        Login login = new Login("user@board.ru", "wrong-pass");
        when(userRepository.findByEmail("user@board.ru")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("wrong-pass", "hashed-password")).thenReturn(false);

        assertFalse(authService.login(login));
    }

    @Test
    void register_shouldReturnFalse_whenEmailAlreadyExists() {
        Register register = new Register("user@board.ru", "password1", "Ivan", "Ivanov",
                "+7(900)000-00-02", ru.skypro.homework.dto.Role.USER);
        when(userRepository.existsByEmail("user@board.ru")).thenReturn(true);

        assertFalse(authService.register(register));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldSaveNewUser_whenEmailIsFree() {
        Register register = new Register("new@board.ru", "password1", "Petr", "Petrov",
                "+7(900)000-00-03", ru.skypro.homework.dto.Role.USER);
        UserEntity newEntity = new UserEntity();
        when(userRepository.existsByEmail("new@board.ru")).thenReturn(false);
        when(userMapper.toEntity(register)).thenReturn(newEntity);
        when(passwordEncoder.encode("password1")).thenReturn("hashed");

        assertTrue(authService.register(register));
        verify(userRepository).save(newEntity);
    }
}
