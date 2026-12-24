package ru.mintroxiss.media_portal.podcast.episode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.podcast.Podcast;
import ru.mintroxiss.media_portal.podcast.PodcastService;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис эпизодов подкаста")
class EpisodeServiceTest {

    private static final long PODCAST_ID = 10L;
    private static final long EPISODE_ID = 23L;
    private static final String URL = "https://example.com/bytecode.mp3";

    private final Podcast podcast = new Podcast(PODCAST_ID, "Внутри JVM", "Анна", null, null);
    private final EpisodeRepository repository;
    private final PodcastService podcastService;
    private final EpisodeService service;

    EpisodeServiceTest(@Mock EpisodeRepository repository, @Mock PodcastService podcastService) {
        this.repository = repository;
        this.podcastService = podcastService;
        this.service = new EpisodeService(repository, Mappers.getMapper(EpisodeMapper.class), podcastService);
    }

    @Test
    @DisplayName("При создании эпизод привязывается к указанному подкасту")
    void creatingEpisodeLinksItToPodcast() {
        when(podcastService.findPodcast(PODCAST_ID)).thenReturn(podcast);
        when(repository.save(any(Episode.class))).thenAnswer(returnsFirstArg());
        EpisodeDto request = EpisodeDto.of(1, "Байткод", URL, 600);

        EpisodeDto created = service.create(PODCAST_ID, request);

        assertThat(created).isEqualTo(request);
        assertThat(podcast.getEpisodes()).hasSize(1);
        Episode episode = podcast.getEpisodes().getFirst();
        assertThat(episode.getPodcast()).isSameAs(podcast);
        verify(repository).save(episode);
    }

    @Test
    @DisplayName("Если подкаст отсутствует, сервис не пытается сохранить эпизод")
    void missingPodcastPreventsEpisodeCreation() {
        when(podcastService.findPodcast(PODCAST_ID))
                .thenThrow(new ResourceNotFoundException("Podcast", PODCAST_ID));
        EpisodeDto request = EpisodeDto.of(1, "Байткод", URL, 600);

        assertThatThrownBy(() -> service.create(PODCAST_ID, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Поиск эпизода в чужом подкасте возвращает пустой результат")
    void episodeOutsidePodcastIsNotFound() {
        when(repository.findByIdAndPodcastId(EPISODE_ID, PODCAST_ID)).thenReturn(Optional.empty());

        Optional<EpisodeDto> found = service.findById(PODCAST_ID, EPISODE_ID);

        assertThat(found).isEmpty();
        verify(repository).findByIdAndPodcastId(EPISODE_ID, PODCAST_ID);
    }

    @Test
    @DisplayName("Смена номера сохраняет подкаст и остальные поля эпизода")
    void renumberingKeepsOwnerAndAudio() {
        var episode = new Episode(1, "Байткод", URL, 600);
        podcast.addEpisode(episode);
        when(repository.findByIdAndPodcastId(EPISODE_ID, PODCAST_ID)).thenReturn(Optional.of(episode));
        var request = new UpdateEpisodeRequest(3, null, null, null);

        EpisodeDto updated = service.update(PODCAST_ID, EPISODE_ID, request);

        assertThat(episode.getPodcast()).isSameAs(podcast);
        assertThat(episode.getNumber()).isEqualTo(3);
        assertThat(updated).isEqualTo(EpisodeDto.of(3, "Байткод", URL, 600));
    }

    @Test
    @DisplayName("Сервис отклоняет изменение эпизода, которого нет в указанном подкасте")
    void updatingEpisodeOutsidePodcastFails() {
        when(repository.findByIdAndPodcastId(EPISODE_ID, PODCAST_ID)).thenReturn(Optional.empty());
        var request = new UpdateEpisodeRequest(null, "Новое название", null, null);

        assertThatThrownBy(() -> service.update(PODCAST_ID, EPISODE_ID, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Episode not found: " + EPISODE_ID);

        verify(repository).findByIdAndPodcastId(EPISODE_ID, PODCAST_ID);
    }

    @Test
    @DisplayName("При удалении сервис отвязывает только выбранный эпизод")
    void deletingEpisodeKeepsOtherEpisodes() {
        var first = new Episode(1, "Байткод", URL, 600);
        var second = new Episode(2, "Память", "https://example.com/memory.mp3", 900);
        podcast.addEpisode(first);
        podcast.addEpisode(second);
        when(podcastService.findPodcast(PODCAST_ID)).thenReturn(podcast);
        when(repository.findByIdAndPodcastId(EPISODE_ID, PODCAST_ID)).thenReturn(Optional.of(first));

        service.delete(PODCAST_ID, EPISODE_ID);

        assertThat(first.getPodcast()).isNull();
        assertThat(podcast.getEpisodes()).containsExactly(second);
        assertThat(second.getPodcast()).isSameAs(podcast);
    }

    @Test
    @DisplayName("Попытка удалить чужой эпизод сохраняет список эпизодов подкаста")
    void deletingEpisodeOutsidePodcastFails() {
        var ownEpisode = new Episode(1, "Байткод", URL, 600);
        podcast.addEpisode(ownEpisode);
        when(podcastService.findPodcast(PODCAST_ID)).thenReturn(podcast);
        when(repository.findByIdAndPodcastId(EPISODE_ID, PODCAST_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(PODCAST_ID, EPISODE_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Episode not found: " + EPISODE_ID);

        verify(repository).findByIdAndPodcastId(EPISODE_ID, PODCAST_ID);
        assertThat(podcast.getEpisodes()).containsExactly(ownEpisode);
    }
}
