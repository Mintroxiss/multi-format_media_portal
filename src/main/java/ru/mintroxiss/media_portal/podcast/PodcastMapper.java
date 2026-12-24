package ru.mintroxiss.media_portal.podcast;

import org.jspecify.annotations.NullMarked;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.mintroxiss.media_portal.common.EntityMapper;
import ru.mintroxiss.media_portal.config.MapperConfiguration;
import ru.mintroxiss.media_portal.podcast.dto.PodcastDto;
import ru.mintroxiss.media_portal.podcast.dto.UpdatePodcastRequest;

@Mapper(config = MapperConfiguration.class)
interface PodcastMapper extends EntityMapper<Podcast, PodcastDto> {

    @Override
    @NullMarked
    @Mapping(target = "episodes", ignore = true)
    Podcast toEntity(PodcastDto dto);

    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "episodes", ignore = true)
    void updateEntity(
        UpdatePodcastRequest request,
        @MappingTarget Podcast podcast
    );
}
