package ru.mintroxiss.media_portal.podcast.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreatePodcastRequest(

    @NotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @NotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    String author
) {
}
