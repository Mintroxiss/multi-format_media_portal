package ru.mintroxiss.media_portal.article.dto;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentDto;

import java.time.Instant;

@Value
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ArticleDto extends ContentDto {

    String text;

    public ArticleDto(
        @Nullable Long id,
        String title,
        String author,
        @Nullable Instant createdAt,
        @Nullable Instant publishedAt,
        String text
    ) {
        super(id, title, author, createdAt, publishedAt);
        this.text = text;
    }

    public static ArticleDto of(String title, String author, String text) {
        return new ArticleDto(null, title, author, null, null, text);
    }
}
