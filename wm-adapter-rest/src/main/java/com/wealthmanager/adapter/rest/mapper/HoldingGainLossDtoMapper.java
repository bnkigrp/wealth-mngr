package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.HoldingGainLossDto;
import com.wealthmanager.domain.HoldingGainLoss;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface HoldingGainLossDtoMapper {

    HoldingGainLossDto toDto(HoldingGainLoss holdingGainLoss);
}
