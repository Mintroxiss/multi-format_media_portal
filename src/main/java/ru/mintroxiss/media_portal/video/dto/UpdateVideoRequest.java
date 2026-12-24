package ru.mintroxiss.media_portal.video.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

public record UpdateVideoRequest(
    @NullOrNotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @NullOrNotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author,

    @URL
    @NullOrNotBlank
    @Size(max = VideoConstraints.URL_MAX_LENGTH)
    @Nullable String url,

    @Positive @Nullable Integer durationSeconds) {
}
