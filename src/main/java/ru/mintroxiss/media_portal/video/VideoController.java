package ru.mintroxiss.media_portal.video;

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
import ru.mintroxiss.media_portal.video.dto.CreateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.VideoDto;

import java.util.List;

@RestController
@RequestMapping("/api/v1/content/videos")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class VideoController implements VideoApi {

    private final VideoService service;

    @Override
    @GetMapping("/{id}")
    public VideoDto find(@PathVariable Long id) {
        return service.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Video", id));
    }

    @Override
    @GetMapping
    public List<VideoDto> findAll(@RequestParam(required = false) @Nullable Boolean published) {
        if (published == null) {
            return service.findAll();
        }

        return published ? service.findAllPublished() :
            service.findAllUnpublished();
    }

    @Override
    @PostMapping
    public ResponseEntity<VideoDto> create(@Valid @RequestBody CreateVideoRequest request) {
        VideoDto dto = VideoDto.of(request.title(), request.author(), request.url(), request.durationSeconds());

        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping("/{id}")
    public VideoDto update(@PathVariable Long id, @Valid @RequestBody UpdateVideoRequest request) {
        return service.update(id, request);
    }

    @Override
    @PatchMapping("/{id}/publish")
    public VideoDto publish(@PathVariable Long id) {
        return service.publish(id);
    }

    @Override
    @PatchMapping("/{id}/unpublish")
    public VideoDto unpublish(@PathVariable Long id) {
        return service.unpublish(id);
    }
}
