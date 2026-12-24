package ru.mintroxiss.media_portal.video.dto;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentDto;

import java.time.Instant;

@Value
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class VideoDto extends ContentDto {

    private String url;

    private int durationSeconds;

    public VideoDto(
        @Nullable Long id,
        String title,
        String author,
        @Nullable Instant createdAt,
        @Nullable Instant publishedAt,
        String url,
        int durationSeconds) {
        super(id, title, author, createdAt, publishedAt);
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    public static VideoDto of(String title, String author, String url, int durationSeconds) {
        return new VideoDto(null, title, author, null, null, url, durationSeconds);
    }
}
