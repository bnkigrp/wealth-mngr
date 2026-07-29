package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.BrokerAccountEntity;
import com.wealthmanager.domain.BrokerAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrokerAccountMapper {

    BrokerAccount toDomain(BrokerAccountEntity entity);

    BrokerAccountEntity toEntity(BrokerAccount domain);
}
