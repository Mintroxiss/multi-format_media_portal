package ru.mintroxiss.media_portal.article.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.mintroxiss.media_portal.common.ContentConstraints;

public record CreateArticleRequest(

    @Schema(example = "Как работает JVM")
    @NotBlank
    @Size(max = ContentConstraints.TITLE_MAX_LENGTH)
    String title,

    @Schema(example = "Анна Смирнова")
    @NotBlank
    @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH)
    String author,

    @Schema(example = "Виртуальная машина Java загружает классы и выполняет байткод.")
    @NotBlank
    @Size(
        min = ArticleConstraints.TEXT_MIN_LENGTH,
        max = ArticleConstraints.TEXT_MAX_LENGTH
    )
    String text
) {
}
