package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.TradeEntity;
import com.wealthmanager.domain.Trade;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface TradeMapper {

    Trade toDomain(TradeEntity entity);

    TradeEntity toEntity(Trade domain);
}
