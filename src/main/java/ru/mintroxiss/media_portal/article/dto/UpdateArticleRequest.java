package ru.mintroxiss.media_portal.article.dto;

import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record UpdateArticleRequest(

    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    @Nullable String title,

    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    @Nullable String author,

    @Size(
        min = ArticleConstraints.TEXT_MIN_LENGTH,
        max = ArticleConstraints.TEXT_MAX_LENGTH
    )
    @Nullable String text
) {
}
