package ru.mintroxiss.media_portal.article.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateArticleRequest(

    @NotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @NotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    String author,

    @NotBlank
    @Size(
        min = ArticleConstraints.TEXT_MIN_LENGTH,
        max = ArticleConstraints.TEXT_MAX_LENGTH
    )
    String text
) {}
