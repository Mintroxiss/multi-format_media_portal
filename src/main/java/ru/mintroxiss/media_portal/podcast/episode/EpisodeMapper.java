package ru.mintroxiss.media_portal.podcast.episode;

import org.jspecify.annotations.NullMarked;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.mintroxiss.media_portal.common.EntityMapper;
import ru.mintroxiss.media_portal.config.MapperConfiguration;
import ru.mintroxiss.media_portal.podcast.episode.dto.EpisodeDto;
import ru.mintroxiss.media_portal.podcast.episode.dto.UpdateEpisodeRequest;

@Mapper(config = MapperConfiguration.class)
interface EpisodeMapper extends EntityMapper<Episode, EpisodeDto> {

    @Override
    @NullMarked
    @Mapping(target = "podcast", ignore = true)
    Episode toEntity(EpisodeDto dto);

    @Mapping(target = "podcast", ignore = true)
    void updateEntity(UpdateEpisodeRequest request, @MappingTarget Episode episode);
}
