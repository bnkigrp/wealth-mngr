package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.HoldingEntity;
import com.wealthmanager.domain.Holding;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface HoldingMapper {

    Holding toDomain(HoldingEntity entity);

    HoldingEntity toEntity(Holding domain);
}
