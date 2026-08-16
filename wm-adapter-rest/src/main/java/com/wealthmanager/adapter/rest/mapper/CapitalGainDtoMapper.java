package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.CapitalGainDto;
import com.wealthmanager.domain.CapitalGain;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface CapitalGainDtoMapper {

    CapitalGainDto toDto(CapitalGain capitalGain);
}
