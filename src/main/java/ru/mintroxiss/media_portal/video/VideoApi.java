package ru.mintroxiss.media_portal.video;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import ru.mintroxiss.media_portal.common.openapi.ApiErrors;
import ru.mintroxiss.media_portal.video.dto.CreateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.VideoDto;

@Tag(name = "Видео", description = "Видеозаписи с URL и длительностью в секундах")
@ApiErrors.ServerError
interface VideoApi {

    @Operation(operationId = "getVideo", summary = "Получить видео по идентификатору")
    @ApiResponse(responseCode = "200", description = "Данные видео")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    VideoDto find(@Parameter(description = "Идентификатор видео", example = "1") Long id);

    @Operation(operationId = "listVideos", summary = "Получить список видео")
    @ApiResponse(responseCode = "200", description = "Список видео")
    @ApiErrors.InvalidParameter
    List<VideoDto> findAll(
            @Parameter(description = "true — опубликованные, false — черновики. Без фильтра возвращаются все записи.")
                    @Nullable
                    Boolean published);

    @Operation(operationId = "createVideo", summary = "Создать черновик видео")
    @ApiResponse(responseCode = "201", description = "Видео создано")
    @ApiErrors.InvalidRequest
    ResponseEntity<VideoDto> create(CreateVideoRequest request);

    @Operation(operationId = "deleteVideo", summary = "Удалить видео")
    @ApiResponse(responseCode = "204", description = "Видео удалено", content = @Content)
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ResponseEntity<Void> delete(@Parameter(description = "Идентификатор видео", example = "1") Long id);

    @Operation(operationId = "updateVideo", summary = "Изменить отдельные поля видео")
    @ApiResponse(responseCode = "200", description = "Видео обновлено")
    @ApiErrors.InvalidRequest
    @ApiErrors.NotFound
    VideoDto update(@Parameter(description = "Идентификатор видео", example = "1") Long id, UpdateVideoRequest request);

    @Operation(
            operationId = "publishVideo",
            summary = "Опубликовать видео",
            description = "При повторном запросе дата публикации сохраняется.")
    @ApiResponse(responseCode = "200", description = "Видео с датой публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    VideoDto publish(@Parameter(description = "Идентификатор видео", example = "1") Long id);

    @Operation(operationId = "unpublishVideo", summary = "Снять видео с публикации")
    @ApiResponse(responseCode = "200", description = "Черновик без даты публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    VideoDto unpublish(@Parameter(description = "Идентификатор видео", example = "1") Long id);
}
