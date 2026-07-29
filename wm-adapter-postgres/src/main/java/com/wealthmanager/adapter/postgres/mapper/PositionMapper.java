package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.PositionEntity;
import com.wealthmanager.domain.Position;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface PositionMapper {

    Position toDomain(PositionEntity entity);

    PositionEntity toEntity(Position domain);
}
