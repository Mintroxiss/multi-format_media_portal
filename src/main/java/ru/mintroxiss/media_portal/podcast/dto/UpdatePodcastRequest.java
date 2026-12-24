package ru.mintroxiss.media_portal.podcast.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

@Schema(example = "{\"title\": \"Внутри JVM с Анной Смирновой\"}")
public record UpdatePodcastRequest(

    @Schema(example = "Внутри JVM")
    @NullOrNotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @Schema(example = "Анна Смирнова")
    @NullOrNotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author
) {
}
