package ru.mintroxiss.media_portal.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateVideoRequest(
    @NotBlank @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @NotBlank @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    String author,

    @URL
    @NotBlank
    @Size(max = VideoConstraints.URL_MAX_LENGTH)
    String url,

    @Positive int durationSeconds) {
}
