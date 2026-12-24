package ru.mintroxiss.media_portal.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
@ToString
public abstract class ContentDto {

    @Schema(example = "1")
    private final @Nullable Long id;

    @Schema(example = "Как работает JVM")
    private final String title;

    @Schema(example = "Анна Смирнова")
    private final String author;

    @Schema(description = "Дата и время создания", example = "2026-03-18T10:00:00Z")
    private final @Nullable Instant createdAt;

    @Schema(description = "Дата публикации. У черновика значение равно null.", example = "2026-03-19T12:30:00Z")
    private final @Nullable Instant publishedAt;

    public ContentDto(String title, String author) {
        this(null, title, author, null, null);
    }
}
