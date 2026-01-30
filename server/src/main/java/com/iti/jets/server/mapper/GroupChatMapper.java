package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.server.model.entity.GroupChatEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface GroupChatMapper {
    GroupChatMapper INSTANCE = Mappers.getMapper(GroupChatMapper.class);

    GroupChatDTO toDto(GroupChatEntity entity);

    GroupChatEntity toEntity(GroupChatDTO dto);

    List<GroupChatDTO> toDtoList(List<GroupChatEntity> entities);

    List<GroupChatEntity> toEntityList(List<GroupChatDTO> dtos);
}