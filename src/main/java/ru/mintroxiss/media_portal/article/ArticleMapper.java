package ru.mintroxiss.media_portal.article;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.mintroxiss.media_portal.article.dto.ArticleDto;
import ru.mintroxiss.media_portal.article.dto.UpdateArticleRequest;
import ru.mintroxiss.media_portal.common.EntityMapper;
import ru.mintroxiss.media_portal.config.MapperConfiguration;

@Mapper(config = MapperConfiguration.class)
interface ArticleMapper extends EntityMapper<Article, ArticleDto> {

    @Mapping(target = "publishedAt", ignore = true)
    void updateEntity(
        UpdateArticleRequest request,
        @MappingTarget Article article
    );
}
