package ru.mintroxiss.media_portal.integration;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.METHOD_NOT_ALLOWED;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNSUPPORTED_MEDIA_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.TEXT_PLAIN;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.mintroxiss.media_portal.support.ContentFixtures.ARTICLE;
import static ru.mintroxiss.media_portal.support.ContentFixtures.ARTICLES;
import static ru.mintroxiss.media_portal.support.ContentFixtures.PODCASTS;
import static ru.mintroxiss.media_portal.support.ContentFixtures.VIDEO;
import static ru.mintroxiss.media_portal.support.ContentFixtures.VIDEOS;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Ошибки HTTP API в формате ProblemDetail")
class ApiErrorIntegrationTest extends ApiIntegrationTest {

    @Test
    @DisplayName("Ответ содержит сообщения для всех некорректных полей видео")
    void validationErrorsAreReportedByField() throws Exception {
        String json = """
                {"title":" ","author":"Анна","url":"не ссылка","durationSeconds":0}
                """;

        expectProblem(post(VIDEOS).contentType(APPLICATION_JSON).content(json), BAD_REQUEST)
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.title").isNotEmpty())
                .andExpect(jsonPath("$.errors.url").isNotEmpty())
                .andExpect(jsonPath("$.errors.durationSeconds").isNotEmpty())
                .andExpect(jsonPath("$.errors.author").doesNotExist());

        mvc.perform(get(VIDEOS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("Некорректное частичное обновление не изменяет статью")
    void invalidPatchKeepsOriginalArticle() throws Exception {
        String item = ARTICLES + "/" + create(ARTICLES, ARTICLE);
        String json = """
                {"title":"Новый заголовок","text":"   "}
                """;

        expectProblem(patch(item).contentType(APPLICATION_JSON).content(json), BAD_REQUEST)
                .andExpect(jsonPath("$.errors.text").isNotEmpty());

        mvc.perform(get(item)).andExpect(status().isOk()).andExpect(content().json(ARTICLE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[]"})
    @DisplayName("Пустое тело, незавершённый JSON и массив вместо объекта возвращают 400")
    void unreadableRequestReturnsBadRequest(String body) throws Exception {
        expectProblem(post(ARTICLES).contentType(APPLICATION_JSON).content(body), BAD_REQUEST);
    }

    @Test
    @DisplayName("Некорректный идентификатор или фильтр публикации возвращает 400")
    void invalidPathAndQueryParametersReturnBadRequest() throws Exception {
        expectProblem(get(ARTICLES + "/abc"), BAD_REQUEST);
        expectProblem(get(VIDEOS).param("published", "unknown"), BAD_REQUEST);
    }

    @ParameterizedTest
    @CsvSource({ARTICLES + ", Article", VIDEOS + ", Video", PODCASTS + ", Podcast"})
    @DisplayName("Обращение к отсутствующей записи возвращает 404 для всех операций по идентификатору")
    void missingContentReturnsNotFound(String path, String resource) throws Exception {
        String missing = path + "/-1";

        expectProblem(get(missing), NOT_FOUND).andExpect(jsonPath("$.detail").value(resource + " not found: -1"));
        expectProblem(patch(missing).contentType(APPLICATION_JSON).content("{}"), NOT_FOUND);
        expectProblem(patch(missing + "/publish"), NOT_FOUND);
        expectProblem(patch(missing + "/unpublish"), NOT_FOUND);
        expectProblem(delete(missing), NOT_FOUND);
    }

    @Test
    @DisplayName("Полная замена через PUT возвращает 405")
    void unsupportedMethodReturnsMethodNotAllowed() throws Exception {
        expectProblem(put(ARTICLES + "/1").contentType(APPLICATION_JSON).content(ARTICLE), METHOD_NOT_ALLOWED);
    }

    @Test
    @DisplayName("Отправка видео с типом text/plain возвращает 415")
    void unsupportedContentTypeReturnsUnsupportedMediaType() throws Exception {
        expectProblem(post(VIDEOS).contentType(TEXT_PLAIN).content(VIDEO), UNSUPPORTED_MEDIA_TYPE);
    }
}
