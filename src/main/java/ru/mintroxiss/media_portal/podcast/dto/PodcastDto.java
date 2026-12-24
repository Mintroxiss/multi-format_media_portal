package ru.mintroxiss.media_portal.podcast.dto;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentDto;

import java.time.Instant;

@Value
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PodcastDto extends ContentDto {

    public PodcastDto(
        @Nullable Long id,
        String title,
        String author,
        @Nullable Instant createdAt,
        @Nullable Instant publishedAt
    ) {
        super(id, title, author, createdAt, publishedAt);
    }

    public static PodcastDto of(String title, String author) {
        return new PodcastDto(null, title, author, null, null);
    }
}
