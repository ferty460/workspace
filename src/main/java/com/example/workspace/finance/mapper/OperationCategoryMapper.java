package com.example.workspace.finance.mapper;

import com.example.workspace.finance.model.OperationCategory;
import com.example.workspace.finance.model.dto.OperationCategoryRequestDto;
import com.example.workspace.finance.model.dto.OperationCategoryResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OperationCategoryMapper {

    OperationCategoryResponseDto toDto(OperationCategory category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    OperationCategory toEntity(OperationCategoryRequestDto dto);

}
