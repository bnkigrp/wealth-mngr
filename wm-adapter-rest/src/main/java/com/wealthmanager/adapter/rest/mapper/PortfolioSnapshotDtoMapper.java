package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.PortfolioSnapshotDto;
import com.wealthmanager.domain.PortfolioSnapshot;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface PortfolioSnapshotDtoMapper {

    PortfolioSnapshotDto toDto(PortfolioSnapshot portfolioSnapshot);
}
