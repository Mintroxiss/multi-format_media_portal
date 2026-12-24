package ru.mintroxiss.media_portal.video.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentDto;

@Schema(description = "Видео")
@Value
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class VideoDto extends ContentDto {

    @Schema(description = "URL видео", format = "uri", example = "https://example.com/videos/jvm.mp4")
    private String url;

    @Schema(description = "Длительность в секундах", example = "900")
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
