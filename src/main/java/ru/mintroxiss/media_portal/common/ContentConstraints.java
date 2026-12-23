package ru.mintroxiss.media_portal.common;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContentConstraints {

    public static final int TITLE_MAX_LENGTH = 255;

    public static final int AUTHOR_MAX_LENGTH = 150;
}
