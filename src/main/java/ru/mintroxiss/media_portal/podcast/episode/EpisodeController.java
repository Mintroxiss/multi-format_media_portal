package ru.mintroxiss.media_portal.podcast.episode;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mintroxiss.media_portal.podcast.episode.dto.CreateEpisodeRequest;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content/podcasts/{podcastId}/episodes")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class EpisodeController {

    private final EpisodeService service;

    @GetMapping
    public List<EpisodeDto> findAll(@PathVariable Long podcastId) {
        return service.findAll(podcastId);
    }

    @GetMapping("/{episodeId}")
    public ResponseEntity<EpisodeDto> find(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        return ResponseEntity.of(service.findById(podcastId, episodeId));
    }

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

    @PatchMapping("/{episodeId}")
    public EpisodeDto update(
        @PathVariable Long podcastId,
        @PathVariable Long episodeId,
        @Valid @RequestBody UpdateEpisodeRequest request
    ) {
        return service.update(podcastId, episodeId, request);
    }

    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleDuplicateNumber(ConstraintViolationException exception) {
        if (!"uq_episode_podcast_number".equals(exception.getConstraintName())) {
            throw exception;
        }

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "Episode number already exists in this podcast"
        );
    }
}
