package ru.mintroxiss.media_portal.podcast;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.podcast.dto.CreatePodcastRequest;
import ru.mintroxiss.media_portal.podcast.dto.PodcastDto;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content/podcasts")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class PodcastController implements PodcastApi {

    private final PodcastService service;

    @Override
    @GetMapping("/{id}")
    public PodcastDto find(@PathVariable Long id) {
        return service.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Podcast", id));
    }

    @Override
    @GetMapping
    public List<PodcastDto> findAll(@RequestParam(required = false) @Nullable Boolean published) {
        if (published == null) {
            return service.findAll();
        }

        return published ?
            service.findAllPublished() :
            service.findAllUnpublished();
    }

    @Override
    @PostMapping
    public ResponseEntity<PodcastDto> create(@Valid @RequestBody CreatePodcastRequest request) {
        PodcastDto dto = PodcastDto.of(request.title(), request.author());

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(dto));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping("/{id}")
    public PodcastDto update(@PathVariable Long id, @Valid @RequestBody UpdatePodcastRequest request) {
        return service.update(id, request);
    }

    @Override
    @PatchMapping("/{id}/publish")
    public PodcastDto publish(@PathVariable Long id) {
        return service.publish(id);
    }

    @Override
    @PatchMapping("/{id}/unpublish")
    public PodcastDto unpublish(@PathVariable Long id) {
        return service.unpublish(id);
    }
}
