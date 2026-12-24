package ru.mintroxiss.media_portal.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import ru.mintroxiss.media_portal.common.service.ContentServiceTest;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.VideoDto;

@DisplayName("Сервис видео")
class VideoServiceTest extends ContentServiceTest<Video, VideoDto, UpdateVideoRequest> {

    VideoServiceTest(@Mock VideoRepository repository) {
        super(
                repository,
                new VideoService(repository, Mappers.getMapper(VideoMapper.class)),
                new Video(ID, "Сборка проекта", "Анна", null, null, "https://example.com/build.mp4", 900));
    }

    @Test
    @DisplayName("Замена файла и длительности сохраняет название, автора и дату публикации видео")
    void replacingVideoKeepsMetadata() {
        content.setPublishedAt(PUBLISHED_AT);
        when(repository.findById(ID)).thenReturn(Optional.of(content));
        var request = new UpdateVideoRequest(null, null, "https://example.com/new.mp4", 360);

        VideoDto updated = service.update(ID, request);

        assertThat(content.getUrl()).isEqualTo(request.url());
        assertThat(content.getDurationSeconds()).isEqualTo(360);
        assertThat(updated.getUrl()).isEqualTo(request.url());
        assertThat(updated.getDurationSeconds()).isEqualTo(360);
        assertThat(updated.getTitle()).isEqualTo("Сборка проекта");
        assertThat(updated.getAuthor()).isEqualTo("Анна");
        assertThat(updated.getPublishedAt()).isEqualTo(PUBLISHED_AT);
    }
}
