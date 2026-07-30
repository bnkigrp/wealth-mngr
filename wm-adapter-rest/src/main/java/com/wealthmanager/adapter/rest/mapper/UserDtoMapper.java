package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.UserDto;
import com.wealthmanager.domain.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {

    UserDto toDto(User user);
}
