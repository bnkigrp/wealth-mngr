package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.BrokerAccountDto;
import com.wealthmanager.domain.BrokerAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrokerAccountDtoMapper {

    BrokerAccountDto toDto(BrokerAccount brokerAccount);
}
