package com.example.workspace.media_library.mapper;

import com.example.workspace.media_library.model.media.UserMedia;
import com.example.workspace.media_library.model.media.dto.response.UserMediaResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProgressMapper.class})
public interface UserMediaMapper {

    @Mapping(source = "media.id", target = "mediaId")
    @Mapping(source = "media.title", target = "title")
    @Mapping(source = "media.type", target = "mediaType")
    @Mapping(source = "media.coverUrl", target = "coverUrl")
    @Mapping(source = "progressList", target = "progress")
    UserMediaResponseDto toDto(UserMedia userMedia);

}
