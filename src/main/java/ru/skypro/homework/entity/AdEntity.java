package ru.skypro.homework.entity;

import io.swagger.v3.oas.models.info.Contact;
import jakarta.persistence.*;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Сущность объявления. Хранится в таблице {@code ads}.
 * Каждое объявление принадлежит ровно одному автору ({@link UserEntity}).
 */
@Entity
@Table(name = "ads")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "price", nullable = false)
    private Integer price;

    @Column(name = "description", nullable = false)
    private String description;

    /**
     * Относительный путь к файлу картинки объявления на диске.
     */
    @Column(name = "image")
    private String image;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    public static Snippet builder() {
    }

    public Contact getAuthor() {
    }

    public Object getPrice() {
    }

    public Object getImage() {
    }
}
