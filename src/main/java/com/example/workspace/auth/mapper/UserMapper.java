package com.example.workspace.auth.mapper;

import com.example.workspace.auth.model.User;
import com.example.workspace.auth.model.dto.UserResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "id", target = "userId")
    UserResponseDto toDto(User user);

}
