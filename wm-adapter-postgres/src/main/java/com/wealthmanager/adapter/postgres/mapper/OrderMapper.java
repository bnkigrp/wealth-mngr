package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.OrderEntity;
import com.wealthmanager.domain.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyMapper.class)
public interface OrderMapper {

    Order toDomain(OrderEntity entity);

    OrderEntity toEntity(Order domain);
}
