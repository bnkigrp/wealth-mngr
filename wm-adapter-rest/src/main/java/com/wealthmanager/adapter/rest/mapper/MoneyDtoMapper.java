package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.MoneyDto;
import com.wealthmanager.domain.Money;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MoneyDtoMapper {

    default MoneyDto toDto(Money money) {
        if (money == null) {
            return null;
        }
        return new MoneyDto(money.amount(), money.currency());
    }

    default Money toDomain(MoneyDto dto) {
        if (dto == null) {
            return null;
        }
        return new Money(dto.amount(), dto.currency());
    }
}
