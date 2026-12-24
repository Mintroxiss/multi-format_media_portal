package ru.mintroxiss.media_portal.video.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

@Schema(example = "{\"durationSeconds\": 925}")
public record UpdateVideoRequest(
        @Schema(example = "Как работает JVM") @NullOrNotBlank @Size(max = ContentConstraints.TITLE_MAX_LENGTH) @Nullable
        String title,

        @Schema(example = "Анна Смирнова") @NullOrNotBlank @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH) @Nullable
        String author,

        @Schema(description = "URL видео", format = "uri", example = "https://example.com/videos/jvm.mp4")
        @URL
        @NullOrNotBlank
        @Size(max = VideoConstraints.URL_MAX_LENGTH)
        @Nullable
        String url,

        @Schema(description = "Длительность в секундах", example = "900") @Positive @Nullable
        Integer durationSeconds) {}
