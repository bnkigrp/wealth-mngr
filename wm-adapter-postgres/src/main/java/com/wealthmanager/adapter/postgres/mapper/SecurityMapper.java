package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.SecurityEntity;
import com.wealthmanager.domain.Security;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SecurityMapper {

    Security toDomain(SecurityEntity entity);

    SecurityEntity toEntity(Security domain);
}
