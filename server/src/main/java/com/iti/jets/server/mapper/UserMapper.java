package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.server.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);


    UserEntity toUser(RegisterRequestDTO dto);

    @Mapping(target = "passwordHash", ignore = true)
    UserDTO toUserDTO(UserEntity entity);
}
