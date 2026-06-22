package ru.skypro.homework.entity;

import jakarta.persistence.*;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Сущность комментария к объявлению. Хранится в таблице {@code comments}.
 * Комментарий привязан к объявлению ({@link AdEntity}) и к автору ({@link UserEntity}).
 */
@Entity
@Table(name = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "text", nullable = false)
    private String text;

    /**
     * Момент создания комментария в миллисекундах от эпохи (epoch millis),
     * как того требует схема {@code Comment} в OpenAPI-спецификации.
     */
    @Column(name = "created_at", nullable = false)
    private Long createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ad_id", nullable = false)
    private AdEntity ad;

    public static Snippet builder() {
    }

    public void setAd(AdEntity otherAd) {
    }
}
