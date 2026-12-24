package ru.mintroxiss.media_portal.common.validation;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.mintroxiss.media_portal.article.dto.CreateArticleRequest;
import ru.mintroxiss.media_portal.article.dto.UpdateArticleRequest;
import ru.mintroxiss.media_portal.podcast.dto.CreatePodcastRequest;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;
import ru.mintroxiss.media_portal.podcast.episode.dto.CreateEpisodeRequest;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;
import ru.mintroxiss.media_portal.video.dto.CreateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;

@DisplayName("Валидация запросов на создание и обновление контента")
class RequestValidationTest {

    private static final String URL = "https://example.com/media/1";
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    @Test
    @DisplayName("Запрос на создание требует заполнения всех текстовых полей")
    void missingFieldsAreRejectedOnCreation() {
        assertThat(invalidFields(new CreateArticleRequest(null, " ", "")))
                .containsExactlyInAnyOrder("title", "author", "text");
        assertThat(invalidFields(new CreateVideoRequest("", null, " ", 60)))
                .containsExactlyInAnyOrder("title", "author", "url");
        assertThat(invalidFields(new CreatePodcastRequest(null, ""))).containsExactlyInAnyOrder("title", "author");
        assertThat(invalidFields(new CreateEpisodeRequest(1, " ", null, 60))).containsExactlyInAnyOrder("title", "url");
    }

    @Test
    @DisplayName("При частичном обновлении остальные поля можно не задавать")
    void partialUpdatesAllowNulls() {
        assertThat(invalidFields(new UpdateArticleRequest(null, null, "Введение\nв Java")))
                .isEmpty();
        assertThat(invalidFields(new UpdateVideoRequest(null, null, URL, null))).isEmpty();
        assertThat(invalidFields(new UpdatePodcastRequest("Подкаст", null))).isEmpty();
        assertThat(invalidFields(new UpdateEpisodeRequest(null, null, null, 1))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n  \r"})
    @DisplayName("Пустые и пробельные строки отклоняются при обновлении")
    void blankFieldsAreRejectedOnUpdate(String blank) {
        assertThat(invalidFields(new UpdateArticleRequest(blank, blank, blank)))
                .containsExactlyInAnyOrder("title", "author", "text");
        assertThat(invalidFields(new UpdateVideoRequest(blank, blank, blank, null)))
                .containsExactlyInAnyOrder("title", "author", "url");
        assertThat(invalidFields(new UpdatePodcastRequest(blank, blank))).containsExactlyInAnyOrder("title", "author");
        assertThat(invalidFields(new UpdateEpisodeRequest(null, blank, blank, null)))
                .containsExactlyInAnyOrder("title", "url");
    }

    @Test
    @DisplayName("Статья с предельной длиной заголовка, автора и текста проходит валидацию")
    void articleLengthLimitsAreInclusive() {
        String title = "а".repeat(255);
        String author = "б".repeat(150);
        String text = "в".repeat(100_000);

        assertThat(invalidFields(new CreateArticleRequest(title, author, text))).isEmpty();
        assertThat(invalidFields(new UpdateArticleRequest(title, author, text))).isEmpty();
        assertThat(invalidFields(new CreateArticleRequest(title + "а", author + "б", text + "в")))
                .containsExactlyInAnyOrder("title", "author", "text");
        assertThat(invalidFields(new UpdateArticleRequest(title + "а", author + "б", text + "в")))
                .containsExactlyInAnyOrder("title", "author", "text");
    }

    @ParameterizedTest
    @ValueSource(strings = {"без ссылки", "/audio/file.mp3", "https://example.com:abc/media"})
    @DisplayName("Некорректный URL отклоняется при создании и обновлении видео и эпизода")
    void invalidMediaUrlsAreRejected(String url) {
        assertThat(invalidFields(new CreateVideoRequest("Видео", "Автор", url, 60)))
                .containsExactly("url");
        assertThat(invalidFields(new UpdateVideoRequest(null, null, url, null))).containsExactly("url");
        assertThat(invalidFields(new CreateEpisodeRequest(1, "Эпизод", url, 60)))
                .containsExactly("url");
        assertThat(invalidFields(new UpdateEpisodeRequest(null, null, url, null)))
                .containsExactly("url");
    }

    @Test
    @DisplayName("Длина ссылки ограничена 2048 символами")
    void mediaUrlLengthIsLimited() {
        String url = URL + "a".repeat(2048 - URL.length());

        assertThat(invalidFields(new CreateVideoRequest("Видео", "Автор", url, 1)))
                .isEmpty();
        assertThat(invalidFields(new CreateEpisodeRequest(1, "Эпизод", url, 1))).isEmpty();
        assertThat(invalidFields(new UpdateVideoRequest(null, null, url + "a", null)))
                .containsExactly("url");
        assertThat(invalidFields(new UpdateEpisodeRequest(null, null, url + "a", null)))
                .containsExactly("url");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("Номер эпизода и длительность должны быть положительными")
    void nonPositiveNumbersAreRejected(int value) {
        assertThat(invalidFields(new CreateVideoRequest("Видео", "Автор", URL, value)))
                .containsExactly("durationSeconds");
        assertThat(invalidFields(new UpdateVideoRequest(null, null, null, value)))
                .containsExactly("durationSeconds");
        assertThat(invalidFields(new CreateEpisodeRequest(value, "Эпизод", URL, value)))
                .containsExactlyInAnyOrder("number", "durationSeconds");
        assertThat(invalidFields(new UpdateEpisodeRequest(value, null, null, value)))
                .containsExactlyInAnyOrder("number", "durationSeconds");
    }

    private static Set<String> invalidFields(Object request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
