package ru.mintroxiss.media_portal.podcast.episode.dto;

import org.jspecify.annotations.Nullable;

import java.time.Instant;

public record EpisodeDto(
    @Nullable Long id,
    int number,
    String title,
    String url,
    int durationSeconds,
    @Nullable Instant createdAt
) {
    public static EpisodeDto of(int number, String title, String url, int durationSeconds) {
        return new EpisodeDto(null, number, title, url, durationSeconds, null);
    }
}
