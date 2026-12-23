package ru.mintroxiss.media_portal.article.dto;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ArticleConstraints {

    static final int TEXT_MIN_LENGTH = 1;

    static final int TEXT_MAX_LENGTH = 100_000;
}
