package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.UserAccountEntity;
import com.wealthmanager.domain.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toDomain(UserAccountEntity entity);

    UserAccountEntity toEntity(User domain);
}
