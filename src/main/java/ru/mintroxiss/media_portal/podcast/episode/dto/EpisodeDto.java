package ru.mintroxiss.media_portal.podcast.episode.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Schema(description = "Эпизод подкаста")
public record EpisodeDto(
        @Schema(example = "5") @Nullable Long id,

        @Schema(description = "Номер эпизода в подкасте", example = "3")
        int number,

        @Schema(example = "Как работает сборщик мусора") String title,

        @Schema(description = "URL аудиофайла", format = "uri", example = "https://example.com/audio/gc.mp3")
        String url,

        @Schema(description = "Длительность в секундах", example = "1800")
        int durationSeconds,

        @Schema(description = "Дата и время создания", example = "2026-03-20T08:30:00Z") @Nullable
        Instant createdAt) {
    public static EpisodeDto of(int number, String title, String url, int durationSeconds) {
        return new EpisodeDto(null, number, title, url, durationSeconds, null);
    }
}
