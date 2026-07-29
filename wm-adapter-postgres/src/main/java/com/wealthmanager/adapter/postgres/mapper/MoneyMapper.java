package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.MoneyEmbeddable;
import com.wealthmanager.domain.Money;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MoneyMapper {

    default Money toDomain(MoneyEmbeddable embeddable) {
        if (embeddable == null) {
            return null;
        }
        return new Money(embeddable.getAmount(), embeddable.getCurrency());
    }

    default MoneyEmbeddable toEmbeddable(Money money) {
        if (money == null) {
            return null;
        }
        return new MoneyEmbeddable(money.amount(), money.currency());
    }
}
