package ru.mintroxiss.media_portal.podcast.episode.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record UpdateEpisodeRequest(

    @Positive
    @Nullable Integer number,

    @Size(min = 1, max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @Size(min = 1, max = EpisodeConstraints.URL_MAX_LENGTH)
    @Nullable String url,

    @Positive
    @Nullable Integer durationSeconds
) {
}
