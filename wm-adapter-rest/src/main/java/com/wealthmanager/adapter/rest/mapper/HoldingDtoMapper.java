package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.HoldingDto;
import com.wealthmanager.domain.Holding;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface HoldingDtoMapper {

    HoldingDto toDto(Holding holding);
}
