package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.PortfolioDto;
import com.wealthmanager.domain.Portfolio;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PortfolioDtoMapper {

    PortfolioDto toDto(Portfolio portfolio);
}
