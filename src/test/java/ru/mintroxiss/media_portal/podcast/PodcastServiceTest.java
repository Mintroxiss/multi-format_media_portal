package ru.mintroxiss.media_portal.podcast;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import ru.mintroxiss.media_portal.common.service.ContentServiceTest;
import ru.mintroxiss.media_portal.podcast.dto.PodcastDto;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;
import ru.mintroxiss.media_portal.podcast.episode.Episode;

@DisplayName("Сервис подкастов")
class PodcastServiceTest extends ContentServiceTest<Podcast, PodcastDto, UpdatePodcastRequest> {

    PodcastServiceTest(@Mock PodcastRepository repository) {
        super(
                repository,
                new PodcastService(repository, Mappers.getMapper(PodcastMapper.class)),
                new Podcast(ID, "Внутри JVM", "Анна", null, null));
    }

    @Test
    @DisplayName("Переименование подкаста сохраняет эпизоды, автора и дату публикации")
    void renamingPodcastKeepsEpisodesAndMetadata() {
        var episode = new Episode(1, "Байткод", "https://example.com/bytecode.mp3", 600);
        content.addEpisode(episode);
        content.setPublishedAt(PUBLISHED_AT);
        when(repository.findById(ID)).thenReturn(Optional.of(content));
        var request = new UpdatePodcastRequest("Внутри Java", null);

        PodcastDto updated = service.update(ID, request);

        assertThat(content.getTitle()).isEqualTo("Внутри Java");
        assertThat(content.getEpisodes()).containsExactly(episode);
        assertThat(episode.getPodcast()).isSameAs(content);
        assertThat(updated.getTitle()).isEqualTo("Внутри Java");
        assertThat(updated.getAuthor()).isEqualTo("Анна");
        assertThat(updated.getPublishedAt()).isEqualTo(PUBLISHED_AT);
    }
}
