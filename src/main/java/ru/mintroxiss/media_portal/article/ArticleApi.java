package ru.mintroxiss.media_portal.article;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import ru.mintroxiss.media_portal.article.dto.ArticleDto;
import ru.mintroxiss.media_portal.article.dto.CreateArticleRequest;
import ru.mintroxiss.media_portal.article.dto.UpdateArticleRequest;
import ru.mintroxiss.media_portal.common.openapi.ApiErrors;

@Tag(name = "Статьи", description = "Публикация и редактирование статей")
@ApiErrors.ServerError
interface ArticleApi {

    @Operation(operationId = "getArticle", summary = "Получить статью по идентификатору")
    @ApiResponse(responseCode = "200", description = "Данные статьи")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ArticleDto find(@Parameter(description = "Идентификатор статьи", example = "1") Long id);

    @Operation(operationId = "listArticles", summary = "Получить список статей")
    @ApiResponse(responseCode = "200", description = "Список статей")
    @ApiErrors.InvalidParameter
    List<ArticleDto> findAll(
            @Parameter(description = "true — опубликованные, false — черновики. Без фильтра возвращаются все записи.")
                    @Nullable
                    Boolean published);

    @Operation(operationId = "createArticle", summary = "Создать черновик статьи")
    @ApiResponse(responseCode = "201", description = "Статья создана")
    @ApiErrors.InvalidRequest
    ResponseEntity<ArticleDto> create(CreateArticleRequest request);

    @Operation(operationId = "deleteArticle", summary = "Удалить статью")
    @ApiResponse(responseCode = "204", description = "Статья удалена", content = @Content)
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ResponseEntity<Void> delete(@Parameter(description = "Идентификатор статьи", example = "1") Long id);

    @Operation(operationId = "updateArticle", summary = "Изменить отдельные поля статьи")
    @ApiResponse(responseCode = "200", description = "Статья обновлена")
    @ApiErrors.InvalidRequest
    @ApiErrors.NotFound
    ArticleDto update(
            @Parameter(description = "Идентификатор статьи", example = "1") Long id, UpdateArticleRequest request);

    @Operation(
            operationId = "publishArticle",
            summary = "Опубликовать статью",
            description = "При повторном запросе дата публикации сохраняется.")
    @ApiResponse(responseCode = "200", description = "Статья с датой публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ArticleDto publish(@Parameter(description = "Идентификатор статьи", example = "1") Long id);

    @Operation(operationId = "unpublishArticle", summary = "Снять статью с публикации")
    @ApiResponse(responseCode = "200", description = "Черновик без даты публикации")
    @ApiErrors.InvalidParameter
    @ApiErrors.NotFound
    ArticleDto unpublish(@Parameter(description = "Идентификатор статьи", example = "1") Long id);
}
