package ru.mintroxiss.media_portal.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.Content;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Article extends Content {

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    Article(
            @Nullable Long id,
            String title,
            String author,
            @Nullable Instant createdAt,
            @Nullable Instant publishedAt,
            String text) {
        super(id, title, author, createdAt, publishedAt);
        this.text = text;
    }

    Article(@NonNull String title, @NonNull String author, String text) {
        super(title, author);
        this.text = text;
    }
}
