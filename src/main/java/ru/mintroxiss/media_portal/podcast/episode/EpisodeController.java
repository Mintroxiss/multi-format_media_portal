package ru.mintroxiss.media_portal.podcast.episode;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.podcast.episode.dto.CreateEpisodeRequest;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content/podcasts/{podcastId}/episodes")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class EpisodeController implements EpisodeApi {

    private final EpisodeService service;

    @Override
    @GetMapping
    public List<EpisodeDto> findAll(@PathVariable Long podcastId) {
        return service.findAll(podcastId);
    }

    @Override
    @GetMapping("/{episodeId}")
    public EpisodeDto find(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        return service.findById(podcastId, episodeId)
            .orElseThrow(() -> new ResourceNotFoundException("Episode", episodeId));
    }

    @Override
    @PostMapping
    public ResponseEntity<EpisodeDto> create(
        @PathVariable Long podcastId,
        @Valid @RequestBody CreateEpisodeRequest request
    ) {
        EpisodeDto dto = EpisodeDto.of(
            request.number(),
            request.title(),
            request.url(),
            request.durationSeconds()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(podcastId, dto));
    }

    @Override
    @PatchMapping("/{episodeId}")
    public EpisodeDto update(
        @PathVariable Long podcastId,
        @PathVariable Long episodeId,
        @Valid @RequestBody UpdateEpisodeRequest request
    ) {
        return service.update(podcastId, episodeId, request);
    }

    @Override
    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }
}
