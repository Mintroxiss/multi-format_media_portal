package ru.mintroxiss.media_portal.podcast.episode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.ContentConstraints;
import ru.mintroxiss.media_portal.podcast.Podcast;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeConstraints;

import java.time.Instant;

@Entity
@Table(name = "episodes")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private @Nullable Long id;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false, length = ContentConstraints.TITLE_MAX_LENGTH)
    private String title;

    @Column(nullable = false, length = EpisodeConstraints.URL_MAX_LENGTH)
    private String url;

    @Column(nullable = false)
    private int durationSeconds;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id", nullable = false)
    private @Nullable Podcast podcast;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private @Nullable Instant createdAt;

    public Episode(int number, String title, String url, int durationSeconds) {
        this.number = number;
        this.title = title;
        this.url = url;
        this.durationSeconds = durationSeconds;
    }
}
