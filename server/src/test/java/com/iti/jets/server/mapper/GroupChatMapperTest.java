package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.GroupChatDTO;
import com.iti.jets.server.model.entity.GroupChatEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class GroupChatMapperTest {

    @Test
    void shouldMapEntityToDto() {
        GroupChatEntity entity = new GroupChatEntity();
        entity.setChatId(10);
        entity.setGroupName("Dev Team");
        entity.setLastMessageContent("Hello");
        entity.setLastMessageTime(LocalDateTime.now());

        GroupChatDTO dto =
                GroupChatMapper.INSTANCE.toDto(entity);

        assertNotNull(dto);
        assertEquals("Dev Team", dto.getGroupName());
        assertEquals("Hello", dto.getLastMessageContent());
    }

    @Test
    void shouldMapDtoToEntity() {
        GroupChatDTO dto = new GroupChatDTO();
        dto.setGroupName("QA Team");

        GroupChatEntity entity =
                GroupChatMapper.INSTANCE.toEntity(dto);

        assertNotNull(entity);
        assertEquals("QA Team", entity.getGroupName());
    }
}
