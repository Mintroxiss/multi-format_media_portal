package ru.mintroxiss.media_portal.video;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.common.service.ContentService;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.VideoDto;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class VideoService implements ContentService<VideoDto, UpdateVideoRequest> {

    private final VideoRepository repository;

    private final VideoMapper mapper;

    @Override
    public VideoDto publish(Long id) {
        Video video = findVideo(id);
        if (video.getPublishedAt() == null) {
            video.setPublishedAt(Instant.now());
        }

        return mapper.toDto(video);
    }

    @Override
    public VideoDto unpublish(Long id) {
        Video video = findVideo(id);
        video.setPublishedAt(null);

        return mapper.toDto(video);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDto> findAllPublished() {
        return mapper.toDtoList(repository.findAllPublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDto> findAllUnpublished() {
        return mapper.toDtoList(repository.findAllUnpublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VideoDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public VideoDto create(VideoDto dto) {
        Video video = mapper.toEntity(dto);

        return mapper.toDto(repository.save(video));
    }

    @Override
    public VideoDto update(Long id, UpdateVideoRequest request) {
        Video video = findVideo(id);
        mapper.updateEntity(request, video);

        return mapper.toDto(video);
    }

    @Override
    public void delete(Long id) {
        Video video = findVideo(id);
        repository.delete(video);
    }

    private Video findVideo(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Video", id));
    }
}
