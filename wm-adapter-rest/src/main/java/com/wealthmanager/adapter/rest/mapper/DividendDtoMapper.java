package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.DividendDto;
import com.wealthmanager.domain.Dividend;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface DividendDtoMapper {

    DividendDto toDto(Dividend dividend);
}
