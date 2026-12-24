package ru.mintroxiss.media_portal.podcast.dto;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

public record UpdatePodcastRequest(

    @NullOrNotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @NullOrNotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author
) {
}
