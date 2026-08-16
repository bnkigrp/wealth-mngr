package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.CagrResultDto;
import com.wealthmanager.domain.CagrResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface CagrResultDtoMapper {

    CagrResultDto toDto(CagrResult cagrResult);
}
