package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.XirrResultDto;
import com.wealthmanager.domain.XirrResult;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface XirrResultDtoMapper {

    XirrResultDto toDto(XirrResult xirrResult);
}
