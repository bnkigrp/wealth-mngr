package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.PortfolioEntity;
import com.wealthmanager.domain.Portfolio;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PortfolioMapper {

    Portfolio toDomain(PortfolioEntity entity);

    PortfolioEntity toEntity(Portfolio domain);
}
