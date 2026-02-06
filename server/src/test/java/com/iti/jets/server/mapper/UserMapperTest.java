package com.iti.jets.server.mapper;

import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.request.RegisterRequestDTO;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.server.model.entity.UserEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void shouldMapRegisterRequestToEntity() {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setUserName("reem");
        dto.setEmail("reem@test.com");

        UserEntity entity =
                UserMapper.INSTANCE.registerRequestDtoToEntity(dto);

        assertNotNull(entity);
        assertEquals("reem", entity.getUserName());
        assertEquals("AVAILABLE", entity.getUserStatus().name());
        assertFalse(entity.isAppearOffline());
        assertFalse(entity.isChatbotEnabled());
        assertNull(entity.getPasswordHash());
    }

    @Test
    void shouldMapEntityToDto() {
        UserEntity entity = new UserEntity();
        entity.setUserId(5);
        entity.setUserName("reem");
        entity.setBio("Test");
        entity.setEmail("r@gmail.com");
        entity.setGender(Gender.FEMALE);

        UserDTO dto = UserMapper.INSTANCE.toUserDTO(entity);

        assertNotNull(dto);
        assertEquals("reem", dto.getUserName());
        assertEquals("Test", dto.getBio());
        assertEquals("r@gmail.com", dto.getEmail());
        assertEquals(Gender.FEMALE, dto.getGender());
    }
}