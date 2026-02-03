package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.server.model.entity.NotificationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface NotificationMapper {

    NotificationMapper INSTANCE = Mappers.getMapper(NotificationMapper.class);

    NotificationDTO toDto(NotificationEntity entity);

    @Mapping(target = "notificationId", ignore = true)
    NotificationEntity toEntity(NotificationDTO dto);

    List<NotificationDTO> toDtoList(List<NotificationEntity> entities);
}