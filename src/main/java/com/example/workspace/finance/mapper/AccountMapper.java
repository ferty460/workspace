package com.example.workspace.finance.mapper;

import com.example.workspace.finance.model.Account;
import com.example.workspace.finance.model.dto.AccountDetailsDto;
import com.example.workspace.finance.model.dto.AccountRequestDto;
import com.example.workspace.finance.model.dto.AccountResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponseDto toDto(Account account);

    AccountDetailsDto toDetailsDto(Account account, long operationsCount);

    @Mapping(source = "balance", target = "money")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "includeInTotalBalance", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Account toEntity(AccountRequestDto dto);

    @Mapping(source = "balance", target = "money")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "includeInTotalBalance", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(AccountRequestDto dto, @MappingTarget Account account);

}