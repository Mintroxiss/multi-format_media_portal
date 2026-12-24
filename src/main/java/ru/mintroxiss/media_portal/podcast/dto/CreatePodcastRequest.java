package ru.mintroxiss.media_portal.podcast.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreatePodcastRequest(

    @Schema(example = "Внутри JVM")
    @NotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @Schema(example = "Анна Смирнова")
    @NotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    String author
) {
}
