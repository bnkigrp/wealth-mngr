package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.BrokerProfileDto;
import com.wealthmanager.domain.BrokerProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrokerProfileDtoMapper {

    BrokerProfileDto toDto(BrokerProfile brokerProfile);
}
