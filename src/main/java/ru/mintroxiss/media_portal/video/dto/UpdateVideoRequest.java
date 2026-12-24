package ru.mintroxiss.media_portal.video.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record UpdateVideoRequest(
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH) @Nullable
    String title,

    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH) @Nullable
    String author,

    @Size(min = 1, max = VideoConstraints.URL_MAX_LENGTH) @Nullable
    String url,

    @Positive @Nullable Integer durationSeconds) {
}
