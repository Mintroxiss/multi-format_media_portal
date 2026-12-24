package ru.mintroxiss.media_portal.podcast;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.common.service.ContentService;
import ru.mintroxiss.media_portal.podcast.dto.PodcastDto;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class PodcastService implements ContentService<PodcastDto, UpdatePodcastRequest> {

    private final PodcastRepository repository;

    private final PodcastMapper mapper;

    @Override
    public PodcastDto publish(Long id) {
        Podcast podcast = findPodcast(id);
        if (podcast.getPublishedAt() == null) {
            podcast.setPublishedAt(Instant.now());
        }

        return mapper.toDto(podcast);
    }

    @Override
    public PodcastDto unpublish(Long id) {
        Podcast podcast = findPodcast(id);
        podcast.setPublishedAt(null);

        return mapper.toDto(podcast);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PodcastDto> findAllPublished() {
        return mapper.toDtoList(repository.findAllPublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PodcastDto> findAllUnpublished() {
        return mapper.toDtoList(repository.findAllUnpublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PodcastDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PodcastDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public PodcastDto create(PodcastDto dto) {
        Podcast podcast = mapper.toEntity(dto);

        return mapper.toDto(repository.save(podcast));
    }

    @Override
    public PodcastDto update(Long id, UpdatePodcastRequest request) {
        Podcast podcast = findPodcast(id);
        mapper.updateEntity(request, podcast);

        return mapper.toDto(podcast);
    }

    @Override
    public void delete(Long id) {
        Podcast podcast = findPodcast(id);
        repository.delete(podcast);
    }

    @Transactional(readOnly = true)
    public Podcast findPodcast(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Podcast", id));
    }
}
