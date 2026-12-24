package ru.mintroxiss.media_portal.video.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateVideoRequest(
        @Schema(example = "Как работает JVM") @NotBlank @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
        String title,

        @Schema(example = "Анна Смирнова") @NotBlank @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
        String author,

        @Schema(description = "URL видео", format = "uri", example = "https://example.com/videos/jvm.mp4")
        @URL
        @NotBlank
        @Size(max = VideoConstraints.URL_MAX_LENGTH)
        String url,

        @Schema(description = "Длительность в секундах", example = "900") @Positive
        int durationSeconds) {}
