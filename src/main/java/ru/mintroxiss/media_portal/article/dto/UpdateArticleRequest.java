package ru.mintroxiss.media_portal.article.dto;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

public record UpdateArticleRequest(

    @NullOrNotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @NullOrNotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author,

    @NullOrNotBlank
    @Size(max = ArticleConstraints.TEXT_MAX_LENGTH)
    @Nullable String text
) {
}
