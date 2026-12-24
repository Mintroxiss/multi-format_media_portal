package ru.mintroxiss.media_portal.podcast.episode.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateEpisodeRequest(

    @Positive
    int number,

    @NotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @URL
    @NotBlank
    @Size(max = EpisodeConstraints.URL_MAX_LENGTH)
    String url,

    @Positive
    int durationSeconds
) {
}
