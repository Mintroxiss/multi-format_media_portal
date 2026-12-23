package ru.mintroxiss.media_portal.common;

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

    private final @Nullable Long id;

    private final String title;

    private final String author;

    private final @Nullable Instant createdAt;

    private final @Nullable Instant publishedAt;

    public ContentDto(String title, String author) {
        this(null, title, author, null, null);
    }
}
