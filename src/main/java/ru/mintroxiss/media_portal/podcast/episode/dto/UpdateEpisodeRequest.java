package ru.mintroxiss.media_portal.podcast.episode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

@Schema(example = "{\"url\": \"https://example.com/audio/gc-remastered.mp3\"}")
public record UpdateEpisodeRequest(
        @Schema(description = "Номер эпизода в подкасте", example = "3") @Positive @Nullable
        Integer number,

        @Schema(example = "Как работает сборщик мусора")
        @NullOrNotBlank
        @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
        @Nullable
        String title,

        @Schema(description = "URL аудиофайла", format = "uri", example = "https://example.com/audio/gc.mp3")
        @URL
        @NullOrNotBlank
        @Size(max = EpisodeConstraints.URL_MAX_LENGTH)
        @Nullable
        String url,

        @Schema(description = "Длительность в секундах", example = "1800") @Positive @Nullable
        Integer durationSeconds) {}
