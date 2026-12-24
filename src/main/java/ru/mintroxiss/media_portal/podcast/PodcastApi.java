package ru.mintroxiss.media_portal.podcast;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import ru.mintroxiss.media_portal.common.openapi.ApiErrors;
import ru.mintroxiss.media_portal.podcast.dto.CreatePodcastRequest;
import ru.mintroxiss.media_portal.podcast.dto.PodcastDto;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;

@Tag(name = "Подкасты", description = "Данные подкастов. Список эпизодов доступен в разделе «Эпизоды».")
@ApiErrors.ServerError
interface PodcastApi {

    @Operation(operationId = "getPodcast", summary = "Получить подкаст по идентификатору")
    @ApiResponse(responseCode = "200", description = "Данные подкаста")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    PodcastDto find(@Parameter(description = "Идентификатор подкаста", example = "1") Long id);

    @Operation(operationId = "listPodcasts", summary = "Получить список подкастов")
    @ApiResponse(responseCode = "200", description = "Список подкастов")
    @ApiErrors.InvalidParameter
    List<PodcastDto> findAll(
            @Parameter(description = "true — опубликованные, false — черновики. Без фильтра возвращаются все записи.")
                    @Nullable
                    Boolean published);

    @Operation(operationId = "createPodcast", summary = "Создать черновик подкаста")
    @ApiResponse(responseCode = "201", description = "Подкаст создан")
    @ApiErrors.InvalidRequest
    ResponseEntity<PodcastDto> create(CreatePodcastRequest request);

    @Operation(operationId = "deletePodcast", summary = "Удалить подкаст вместе с эпизодами")
    @ApiResponse(responseCode = "204", description = "Подкаст удалён вместе с эпизодами", content = @Content)
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ResponseEntity<Void> delete(@Parameter(description = "Идентификатор подкаста", example = "1") Long id);

    @Operation(operationId = "updatePodcast", summary = "Изменить отдельные поля подкаста")
    @ApiResponse(responseCode = "200", description = "Подкаст обновлён")
    @ApiErrors.InvalidRequest
    @ApiErrors.NotFound
    PodcastDto update(
            @Parameter(description = "Идентификатор подкаста", example = "1") Long id, UpdatePodcastRequest request);

    @Operation(
            operationId = "publishPodcast",
            summary = "Опубликовать подкаст",
            description = "При повторном запросе дата публикации сохраняется.")
    @ApiResponse(responseCode = "200", description = "Подкаст с датой публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    PodcastDto publish(@Parameter(description = "Идентификатор подкаста", example = "1") Long id);

    @Operation(operationId = "unpublishPodcast", summary = "Снять подкаст с публикации")
    @ApiResponse(responseCode = "200", description = "Черновик без даты публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    PodcastDto unpublish(@Parameter(description = "Идентификатор подкаста", example = "1") Long id);
}
