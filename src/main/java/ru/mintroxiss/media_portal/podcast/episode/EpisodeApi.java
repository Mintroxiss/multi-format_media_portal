package ru.mintroxiss.media_portal.podcast.episode;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import ru.mintroxiss.media_portal.common.openapi.ApiErrors;
import ru.mintroxiss.media_portal.podcast.episode.dto.CreateEpisodeRequest;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

@Tag(name = "Эпизоды", description = "Эпизоды одного подкаста. У каждого эпизода свой номер внутри подкаста.")
@ApiErrors.ServerError
interface EpisodeApi {

    @Operation(operationId = "listEpisodes", summary = "Получить эпизоды подкаста по возрастанию номера")
    @ApiResponse(responseCode = "200", description = "Список эпизодов")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    List<EpisodeDto> findAll(@Parameter(description = "Идентификатор подкаста", example = "1") Long podcastId);

    @Operation(
            operationId = "getEpisode",
            summary = "Получить эпизод",
            description = "Если эпизод принадлежит другому подкасту, сервер вернёт 404.")
    @ApiResponse(responseCode = "200", description = "Данные эпизода")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    EpisodeDto find(
            @Parameter(description = "Идентификатор подкаста", example = "1") Long podcastId,
            @Parameter(description = "Идентификатор эпизода", example = "5") Long episodeId);

    @Operation(operationId = "createEpisode", summary = "Добавить эпизод в подкаст")
    @ApiResponse(responseCode = "201", description = "Эпизод добавлен")
    @ApiErrors.InvalidRequest
    @ApiErrors.NotFound
    @ApiErrors.DuplicateEpisodeNumber
    ResponseEntity<EpisodeDto> create(
            @Parameter(description = "Идентификатор подкаста", example = "1") Long podcastId,
            CreateEpisodeRequest request);

    @Operation(operationId = "updateEpisode", summary = "Изменить отдельные поля эпизода")
    @ApiResponse(responseCode = "200", description = "Эпизод обновлён")
    @ApiErrors.InvalidRequest
    @ApiErrors.NotFound
    @ApiErrors.DuplicateEpisodeNumber
    EpisodeDto update(
            @Parameter(description = "Идентификатор подкаста", example = "1") Long podcastId,
            @Parameter(description = "Идентификатор эпизода", example = "5") Long episodeId,
            UpdateEpisodeRequest request);

    @Operation(operationId = "deleteEpisode", summary = "Удалить эпизод")
    @ApiResponse(responseCode = "204", description = "Эпизод удалён", content = @Content)
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ResponseEntity<Void> delete(
            @Parameter(description = "Идентификатор подкаста", example = "1") Long podcastId,
            @Parameter(description = "Идентификатор эпизода", example = "5") Long episodeId);
}
