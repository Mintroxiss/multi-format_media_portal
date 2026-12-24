package ru.mintroxiss.media_portal.podcast;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import ru.mintroxiss.media_portal.common.Content;
import ru.mintroxiss.media_portal.podcast.episode.Episode;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "podcasts")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Podcast extends Content {

    @OneToMany(
        mappedBy = "podcast",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("number ASC")
    @Setter(AccessLevel.NONE)
    private List<Episode> episodes = new ArrayList<>();

    public Podcast(
        @Nullable Long id,
        String title,
        String author,
        @Nullable Instant createdAt,
        @Nullable Instant publishedAt
    ) {
        super(id, title, author, createdAt, publishedAt);
    }

    public Podcast(String title, String author) {
        super(title, author);
    }

    public List<Episode> getEpisodes() {
        return Collections.unmodifiableList(episodes);
    }

    public void addEpisode(Episode episode) {
        episodes.add(episode);
        episode.setPodcast(this);
    }

    public void removeEpisode(Episode episode) {
        if (episodes.remove(episode)) {
            episode.setPodcast(null);
        }
    }
}
