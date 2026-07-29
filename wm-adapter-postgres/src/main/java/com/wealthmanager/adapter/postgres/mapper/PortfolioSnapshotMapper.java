package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.PortfolioSnapshotEntity;
import com.wealthmanager.domain.PortfolioSnapshot;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface PortfolioSnapshotMapper {

    PortfolioSnapshot toDomain(PortfolioSnapshotEntity entity);

    PortfolioSnapshotEntity toEntity(PortfolioSnapshot domain);
}
