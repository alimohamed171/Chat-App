package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.enums.NotificationType;
import com.iti.jets.server.model.entity.NotificationEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotificationMapperTest {

    @Test
    void shouldMapDtoToEntityCorrectly() {
        NotificationDTO dto = new NotificationDTO();
        dto.setReceiverId(8);
        dto.setSenderId(2);
        dto.setNotificationType(NotificationType.MESSAGE);
        dto.setContent("New message from Reem");
        dto.setTime(LocalDateTime.now());

        NotificationEntity entity =
                NotificationMapper.INSTANCE.toEntity(dto);

        assertEquals(dto.getReceiverId(), entity.getReceiverId());
        assertEquals(dto.getSenderId(), entity.getSenderId());
        assertEquals(dto.getNotificationType(), entity.getNotificationType());
        assertEquals(dto.getContent(), entity.getContent());
        assertEquals(dto.getTime(), entity.getTime());
    }
}

