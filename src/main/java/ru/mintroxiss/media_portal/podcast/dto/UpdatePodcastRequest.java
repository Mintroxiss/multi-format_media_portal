package ru.mintroxiss.media_portal.podcast.dto;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record UpdatePodcastRequest(

    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author
) {
}
