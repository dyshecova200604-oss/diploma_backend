package ru.skypro.homework.entity;

import jakarta.persistence.*;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Сущность пользователя приложения. Хранится в таблице {@code users}.
 * <p>
 * Поле {@link #email} используется как логин при авторизации (HTTP Basic Auth),
 * пароль хранится в виде BCrypt-хэша.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    /**
     * BCrypt-хэш пароля. В DTO наружу никогда не отдаётся.
     */
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    /**
     * Относительный путь к файлу аватарки на диске (например {@code /images/avatar_3.png}).
     * Может быть {@code null}, если пользователь не загружал аватар.
     */
    @Column(name = "image")
    private String image;

    public static Snippet builder() {
    }

    public Object getPassword() {
    }

    public void setImage(String newImagePath) {
    }

    public String getImage() {
    }
}
