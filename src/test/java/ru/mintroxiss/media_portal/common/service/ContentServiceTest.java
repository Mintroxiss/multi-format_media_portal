package ru.mintroxiss.media_portal.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mintroxiss.media_portal.common.Content;
import ru.mintroxiss.media_portal.common.ContentDto;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
public abstract class ContentServiceTest<E extends Content, D extends ContentDto, U> {

    protected static final long ID = 42L;
    protected static final Instant PUBLISHED_AT = Instant.parse("2026-03-19T12:30:00Z");

    protected final JpaRepository<E, Long> repository;
    protected final ContentService<D, U> service;
    protected final E content;

    protected ContentServiceTest(JpaRepository<E, Long> repository, ContentService<D, U> service, E content) {
        this.repository = repository;
        this.service = service;
        this.content = content;
    }

    @Test
    @DisplayName("При первой публикации дата устанавливается в сущности и возвращается в DTO")
    protected void publishingDraftSetsPublicationTime() {
        when(repository.findById(ID)).thenReturn(Optional.of(content));

        D published = service.publish(ID);

        assertThat(content.getPublishedAt()).isNotNull();
        assertThat(published.getPublishedAt()).isEqualTo(content.getPublishedAt());
    }

    @Test
    @DisplayName("Повторная публикация сохраняет исходную дату")
    protected void republishingKeepsOriginalTime() {
        content.setPublishedAt(PUBLISHED_AT);
        when(repository.findById(ID)).thenReturn(Optional.of(content));

        D published = service.publish(ID);

        assertThat(content.getPublishedAt()).isEqualTo(PUBLISHED_AT);
        assertThat(published.getPublishedAt()).isEqualTo(PUBLISHED_AT);
    }

    @Test
    @DisplayName("Снятие с публикации очищает дату в сущности и DTO")
    protected void unpublishingClearsPublicationTime() {
        content.setPublishedAt(PUBLISHED_AT);
        when(repository.findById(ID)).thenReturn(Optional.of(content));

        D draft = service.unpublish(ID);

        assertThat(content.getPublishedAt()).isNull();
        assertThat(draft.getPublishedAt()).isNull();
    }

    @Test
    @DisplayName("Нельзя опубликовать отсутствующую запись")
    protected void publishingMissingContentFails() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.publish(ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(String.valueOf(ID));
    }

    @Test
    @DisplayName("При удалении сервис передаёт репозиторию найденную запись")
    protected void deleteRemovesRequestedContent() {
        when(repository.findById(ID)).thenReturn(Optional.of(content));

        service.delete(ID);

        verify(repository).delete(content);
    }

    @Test
    @DisplayName("Удаление отсутствующей записи приводит к ошибке")
    protected void deletingMissingContentFails() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(ID)).isInstanceOf(ResourceNotFoundException.class);
    }
}
