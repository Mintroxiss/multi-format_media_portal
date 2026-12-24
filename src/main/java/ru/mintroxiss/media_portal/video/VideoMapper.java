package ru.mintroxiss.media_portal.video;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.mintroxiss.media_portal.common.EntityMapper;
import ru.mintroxiss.media_portal.config.MapperConfiguration;
import ru.mintroxiss.media_portal.video.dto.UpdateVideoRequest;
import ru.mintroxiss.media_portal.video.dto.VideoDto;

@Mapper(config = MapperConfiguration.class)
interface VideoMapper extends EntityMapper<Video, VideoDto> {

    @Mapping(target = "publishedAt", ignore = true)
    void updateEntity(UpdateVideoRequest request, @MappingTarget Video video);
}
