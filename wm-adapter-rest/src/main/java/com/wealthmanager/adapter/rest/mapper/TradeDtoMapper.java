package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.TradeDto;
import com.wealthmanager.domain.Trade;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface TradeDtoMapper {

    TradeDto toDto(Trade trade);
}
