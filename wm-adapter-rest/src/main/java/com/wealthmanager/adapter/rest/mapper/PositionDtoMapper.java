package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.PositionDto;
import com.wealthmanager.domain.Position;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface PositionDtoMapper {

    PositionDto toDto(Position position);
}
