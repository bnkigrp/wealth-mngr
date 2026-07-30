package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.OrderDto;
import com.wealthmanager.domain.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = MoneyDtoMapper.class)
public interface OrderDtoMapper {

    OrderDto toDto(Order order);
}
