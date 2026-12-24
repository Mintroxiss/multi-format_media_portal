package ru.mintroxiss.media_portal.article;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import ru.mintroxiss.media_portal.article.dto.ArticleDto;
import ru.mintroxiss.media_portal.article.dto.UpdateArticleRequest;
import ru.mintroxiss.media_portal.common.service.ContentServiceTest;

@DisplayName("Сервис статей")
class ArticleServiceTest extends ContentServiceTest<Article, ArticleDto, UpdateArticleRequest> {

    ArticleServiceTest(@Mock ArticleRepository repository) {
        super(
                repository,
                new ArticleService(repository, Mappers.getMapper(ArticleMapper.class)),
                new Article(ID, "Как работает JVM", "Анна", null, null, "Первая редакция"));
    }

    @Test
    @DisplayName("Правка текста сохраняет заголовок, автора и дату публикации статьи")
    void editingTextKeepsArticleMetadata() {
        content.setPublishedAt(PUBLISHED_AT);
        when(repository.findById(ID)).thenReturn(Optional.of(content));
        var request = new UpdateArticleRequest(null, null, "Вторая редакция");

        ArticleDto updated = service.update(ID, request);

        assertThat(content.getText()).isEqualTo("Вторая редакция");
        assertThat(updated.getText()).isEqualTo("Вторая редакция");
        assertThat(updated.getTitle()).isEqualTo("Как работает JVM");
        assertThat(updated.getAuthor()).isEqualTo("Анна");
        assertThat(updated.getPublishedAt()).isEqualTo(PUBLISHED_AT);
    }
}
