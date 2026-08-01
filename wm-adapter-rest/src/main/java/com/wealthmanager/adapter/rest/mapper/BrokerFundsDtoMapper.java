package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.BrokerFundsDto;
import com.wealthmanager.domain.BrokerFunds;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface BrokerFundsDtoMapper {

    BrokerFundsDto toDto(BrokerFunds brokerFunds);
}
