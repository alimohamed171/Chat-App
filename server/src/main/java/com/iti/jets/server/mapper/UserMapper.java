package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.UserDto;
import com.iti.jets.common.model.dto.request.user.UserRegistrationRequest;
import com.iti.jets.server.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);


    UserEntity toUser(UserRegistrationRequest dto);

    @Mapping(target = "passwordHash", ignore = true)
    UserDto toUserDTO(UserEntity entity);
}
