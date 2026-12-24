package ru.mintroxiss.media_portal.podcast.episode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateEpisodeRequest(
        @Schema(description = "Номер эпизода в подкасте", example = "3") @Positive
        int number,

        @Schema(example = "Как работает сборщик мусора") @NotBlank @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
        String title,

        @Schema(description = "URL аудиофайла", format = "uri", example = "https://example.com/audio/gc.mp3")
        @URL
        @NotBlank
        @Size(max = EpisodeConstraints.URL_MAX_LENGTH)
        String url,

        @Schema(description = "Длительность в секундах", example = "1800") @Positive
        int durationSeconds) {}
