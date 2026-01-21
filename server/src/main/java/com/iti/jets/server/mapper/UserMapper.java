package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.server.model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    /**
     * Register request → Entity
     * passwordHash is set later in service layer
     */
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "userStatus", constant = "AVAILABLE")
    @Mapping(target = "appearOffline", constant = "false")
    @Mapping(target = "chatbotEnabled", constant = "false")
    UserEntity registerRequestDtoToEntity(RegisterRequestDTO dto);

    /**
     * Entity → DTO
     */
    UserDTO toUserDTO(UserEntity entity);

    /**
     * List mapping
     */
    List<UserDTO> toDtoList(List<UserEntity> entities);
}
