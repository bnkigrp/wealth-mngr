package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.DividendEntity;
import com.wealthmanager.domain.Dividend;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface DividendMapper {

    Dividend toDomain(DividendEntity entity);

    DividendEntity toEntity(Dividend domain);
}
