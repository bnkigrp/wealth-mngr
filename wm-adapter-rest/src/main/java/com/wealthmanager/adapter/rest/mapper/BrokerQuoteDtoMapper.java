package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.BrokerQuoteDto;
import com.wealthmanager.domain.BrokerQuote;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface BrokerQuoteDtoMapper {

    BrokerQuoteDto toDto(BrokerQuote brokerQuote);
}
