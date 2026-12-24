package ru.mintroxiss.media_portal.article;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mintroxiss.media_portal.article.dto.ArticleDto;
import ru.mintroxiss.media_portal.article.dto.UpdateArticleRequest;
import ru.mintroxiss.media_portal.common.exception.ResourceNotFoundException;
import ru.mintroxiss.media_portal.common.service.ContentService;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class ArticleService implements ContentService<ArticleDto, UpdateArticleRequest> {

    private final ArticleRepository repository;

    private final ArticleMapper mapper;

    @Override
    public ArticleDto publish(Long id) {
        Article article = findArticle(id);
        if (article.getPublishedAt() == null) {
            article.setPublishedAt(Instant.now());
        }

        return mapper.toDto(article);
    }

    @Override
    public ArticleDto unpublish(Long id) {
        Article article = findArticle(id);
        article.setPublishedAt(null);

        return mapper.toDto(article);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDto> findAllPublished() {
        return mapper.toDtoList(repository.findAllPublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDto> findAllUnpublished() {
        return mapper.toDtoList(repository.findAllUnpublished());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ArticleDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public ArticleDto create(ArticleDto dto) {
        Article article = mapper.toEntity(dto);

        return mapper.toDto(repository.save(article));
    }

    @Override
    public ArticleDto update(Long id, UpdateArticleRequest request) {
        Article article = findArticle(id);
        mapper.updateEntity(request, article);

        return mapper.toDto(article);
    }

    @Override
    public void delete(Long id) {
        Article article = findArticle(id);
        repository.delete(article);
    }

    private Article findArticle(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Article", id));
    }
}
