package ru.mintroxiss.media_portal.podcast.episode.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

public record UpdateEpisodeRequest(

    @Positive
    @Nullable Integer number,

    @NullOrNotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @URL
    @NullOrNotBlank
    @Size(max = EpisodeConstraints.URL_MAX_LENGTH)
    @Nullable String url,

    @Positive
    @Nullable Integer durationSeconds
) {
}
