package ru.mintroxiss.media_portal.podcast;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.mintroxiss.media_portal.podcast.episode.Episode;

@DisplayName("Связь подкаста с эпизодами")
class PodcastTest {

    private final Podcast podcast = new Podcast("Внутри JVM", "Анна");
    private final Episode episode = new Episode(1, "Байткод", "https://example.com/bytecode.mp3", 600);

    @Test
    @DisplayName("При добавлении эпизода устанавливаются обе стороны связи")
    void addingEpisodeLinksBothSides() {
        podcast.addEpisode(episode);

        assertThat(podcast.getEpisodes()).containsExactly(episode);
        assertThat(episode.getPodcast()).isSameAs(podcast);
    }

    @Test
    @DisplayName("После удаления эпизода обе стороны связи очищаются")
    void removingEpisodeUnlinksBothSides() {
        podcast.addEpisode(episode);

        podcast.removeEpisode(episode);

        assertThat(podcast.getEpisodes()).isEmpty();
        assertThat(episode.getPodcast()).isNull();
    }

    @Test
    @DisplayName("Удаление чужого эпизода сохраняет его связь с исходным подкастом")
    void removingAnotherPodcastsEpisodeKeepsOwner() {
        Podcast other = new Podcast("Экосистема Java", "Антон");
        podcast.addEpisode(episode);

        other.removeEpisode(episode);

        assertThat(podcast.getEpisodes()).containsExactly(episode);
        assertThat(episode.getPodcast()).isSameAs(podcast);
    }

    @Test
    @DisplayName("Список эпизодов защищён от прямого изменения")
    void episodeListIsUnmodifiable() {
        assertThatThrownBy(() -> podcast.getEpisodes().add(episode))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
