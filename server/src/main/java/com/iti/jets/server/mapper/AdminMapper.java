package com.iti.jets.server.mapper;

import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.dtos.AdminRegisterRequestDTO;
import com.iti.jets.server.model.entity.AdminEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface AdminMapper {

    AdminMapper INSTANCE = Mappers.getMapper(AdminMapper.class);

    /**
     * Register request → Entity
     * passwordHash is set later in service layer
     */
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    AdminEntity registerRequestDtoToEntity(AdminRegisterRequestDTO dto);

    /**
     * Entity → DTO
     */
    AdminDTO toAdminDTO(AdminEntity entity);

    /**
     * List mapping
     */
    List<AdminDTO> toDtoList(List<AdminEntity> entities);
}
