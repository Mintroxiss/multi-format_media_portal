package ru.mintroxiss.media_portal.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.mintroxiss.media_portal.support.ContentFixtures.ARTICLE;
import static ru.mintroxiss.media_portal.support.ContentFixtures.ARTICLES;
import static ru.mintroxiss.media_portal.support.ContentFixtures.PODCAST;
import static ru.mintroxiss.media_portal.support.ContentFixtures.PODCASTS;
import static ru.mintroxiss.media_portal.support.ContentFixtures.VIDEO;
import static ru.mintroxiss.media_portal.support.ContentFixtures.VIDEOS;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Управление статьями, видео и подкастами")
class ContentApiIntegrationTest extends ApiIntegrationTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("contentTypes")
    @DisplayName("Новая запись сохраняется как черновик и доступна по идентификатору")
    void createdDraftCanBeRead(String path, String json) throws Exception {
        long id = create(path, json);

        mvc.perform(get(path + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().json(json))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.publishedAt").doesNotExist());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contentTypes")
    @DisplayName("После удаления запись отсутствует в списке и недоступна по идентификатору")
    void deletedContentDisappears(String path, String json) throws Exception {
        long id = create(path, json);
        String item = path + "/" + id;

        mvc.perform(delete(item))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        expectProblem(get(item), NOT_FOUND);
        expectProblem(delete(item), NOT_FOUND);
        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contentTypes")
    @DisplayName("Фильтр разделяет опубликованные записи и черновики")
    void publicationFilterSeparatesDrafts(String path, String json) throws Exception {
        long draftId = create(path, json);
        long publishedId = create(path, json);

        mvc.perform(patch(path + "/{id}/publish", publishedId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publishedAt").isNotEmpty());

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(path).param("published", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(publishedId));
        mvc.perform(get(path).param("published", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(draftId));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contentTypes")
    @DisplayName("Снятие с публикации возвращает запись в черновики")
    void unpublishedContentBecomesDraft(String path, String json) throws Exception {
        long id = create(path, json);
        String item = path + "/" + id;
        mvc.perform(patch(item + "/publish")).andExpect(status().isOk());

        mvc.perform(patch(item + "/unpublish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publishedAt").doesNotExist());

        mvc.perform(get(path).param("published", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(path).param("published", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contentTypes")
    @DisplayName("Повторная публикация и редактирование сохраняют исходную дату публикации")
    void publicationTimeSurvivesRepublishingAndEditing(String path, String json) throws Exception {
        long id = create(path, json);
        String item = path + "/" + id;
        mvc.perform(patch(item + "/publish")).andExpect(status().isOk());
        byte[] response = mvc.perform(get(item))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();
        String publishedAt = mapper.readTree(response).required("publishedAt").stringValue();
        assertThat(publishedAt).isNotBlank();

        mvc.perform(patch(item + "/publish"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publishedAt").value(publishedAt));
        mvc.perform(patch(item).contentType(APPLICATION_JSON).content("""
                {"title":"Новое название","author":null}
                """)).andExpect(status().isOk());

        mvc.perform(get(item))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Новое название"))
                .andExpect(jsonPath("$.author").value("Анна"))
                .andExpect(jsonPath("$.publishedAt").value(publishedAt));
    }

    @Test
    @DisplayName("При замене текста статьи сохраняются заголовок и автор")
    void changingTextKeepsArticleMetadata() throws Exception {
        String article = ARTICLES + "/" + create(ARTICLES, ARTICLE);

        mvc.perform(patch(article).contentType(APPLICATION_JSON).content("""
                {"text":"Новая редакция"}
                """)).andExpect(status().isOk());

        mvc.perform(get(article))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Как работает JVM"))
                .andExpect(jsonPath("$.author").value("Анна"))
                .andExpect(jsonPath("$.text").value("Новая редакция"));
    }

    @Test
    @DisplayName("Ссылка и длительность видео обновляются независимо от заголовка")
    void videoUrlAndDurationCanBeChanged() throws Exception {
        String video = VIDEOS + "/" + create(VIDEOS, VIDEO);
        String update = """
                {"url":"https://example.com/new.mp4","durationSeconds":360}
                """;

        mvc.perform(patch(video).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(content().json(update));

        mvc.perform(get(video))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Сборка проекта"))
                .andExpect(content().json(update));
    }

    private static Stream<Arguments> contentTypes() {
        return Stream.of(Arguments.of(ARTICLES, ARTICLE), Arguments.of(VIDEOS, VIDEO), Arguments.of(PODCASTS, PODCAST));
    }
}
