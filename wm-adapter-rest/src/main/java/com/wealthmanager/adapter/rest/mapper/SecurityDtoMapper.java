package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.SecurityDto;
import com.wealthmanager.domain.Security;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SecurityDtoMapper {

    SecurityDto toDto(Security security);
}
