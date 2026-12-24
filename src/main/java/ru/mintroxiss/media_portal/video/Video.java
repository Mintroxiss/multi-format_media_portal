package ru.mintroxiss.media_portal.video;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.Content;
import ru.mintroxiss.media_portal.video.dto.VideoConstraints;

@Entity
@Table(name = "videos")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Video extends Content {

    @Column(nullable = false, length = VideoConstraints.URL_MAX_LENGTH)
    private String url;

    @Column(nullable = false)
    private int durationSeconds;

    Video(
            @Nullable Long id,
            @NonNull String title,
            @NonNull String author,
            @Nullable Instant createdAt,
            @Nullable Instant publishedAt,
            String url,
            int durationSeconds) {
        super(id, title, author, createdAt, publishedAt);
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    Video(@NonNull String title, @NonNull String author, String url, int durationSeconds) {
        this(null, title, author, null, null, url, durationSeconds);
    }
}
