package ru.mintroxiss.media_portal.article.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.common.validation.NullOrNotBlank;

@Schema(example = "{\"title\": \"Как JVM выполняет байткод\"}")
public record UpdateArticleRequest(
        @Schema(example = "Как работает JVM") @NullOrNotBlank @Size(max = ContentConstraints.TITLE_MAX_LENGTH) @Nullable
        String title,

        @Schema(example = "Анна Смирнова") @NullOrNotBlank @Size(max = ContentConstraints.AUTHOR_MAX_LENGTH) @Nullable
        String author,

        @Schema(example = "Виртуальная машина Java загружает классы и выполняет байткод.")
        @NullOrNotBlank
        @Size(max = ArticleConstraints.TEXT_MAX_LENGTH)
        @Nullable
        String text) {}
