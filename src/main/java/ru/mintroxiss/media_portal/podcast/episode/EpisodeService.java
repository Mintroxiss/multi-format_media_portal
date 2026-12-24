package ru.mintroxiss.media_portal.podcast.episode;

import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.podcast.Podcast;
import ru.mintroxiss.media_portal.podcast.PodcastService;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class EpisodeService {

    private final EpisodeRepository repository;

    private final EpisodeMapper mapper;

    private final PodcastService podcastService;

    @Transactional(readOnly = true)
    public List<EpisodeDto> findAll(Long podcastId) {
        Podcast podcast = podcastService.findPodcast(podcastId);
        return mapper.toDtoList(podcast.getEpisodes());
    }

    @Transactional(readOnly = true)
    public Optional<EpisodeDto> findById(Long podcastId, Long episodeId) {
        return repository.findByIdAndPodcastId(episodeId, podcastId).map(mapper::toDto);
    }

    public EpisodeDto create(Long podcastId, EpisodeDto dto) {
        Podcast podcast = podcastService.findPodcast(podcastId);
        Episode episode = mapper.toEntity(dto);
        podcast.addEpisode(episode);

        return mapper.toDto(repository.save(episode));
    }

    public EpisodeDto update(Long podcastId, Long episodeId, UpdateEpisodeRequest request) {
        Episode episode = findEpisode(podcastId, episodeId);
        mapper.updateEntity(request, episode);

        return mapper.toDto(episode);
    }

    public void delete(Long podcastId, Long episodeId) {
        Podcast podcast = podcastService.findPodcast(podcastId);
        Episode episode = findEpisode(podcastId, episodeId);
        podcast.removeEpisode(episode);
    }

    private Episode findEpisode(Long podcastId, Long episodeId) {
        return repository
                .findByIdAndPodcastId(episodeId, podcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Episode", episodeId));
    }
}
