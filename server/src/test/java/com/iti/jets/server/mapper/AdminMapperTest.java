package com.iti.jets.server.mapper;

import com.iti.jets.server.model.dtos.AdminDTO;
import com.iti.jets.server.model.dtos.AdminRegisterRequestDTO;
import com.iti.jets.server.model.entity.AdminEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminMapperTest {

    @Test
    void shouldMapRegisterRequestToEntity() {
        AdminRegisterRequestDTO dto = new AdminRegisterRequestDTO();
        dto.setUserName("admin");
        dto.setEmail("admin@test.com");

        AdminEntity entity =
                AdminMapper.INSTANCE.registerRequestDtoToEntity(dto);

        assertNotNull(entity);
        assertEquals("admin", entity.getUserName());
        assertEquals("admin@test.com", entity.getEmail());
        assertNull(entity.getPasswordHash()); // ignored
    }

    @Test
    void shouldMapEntityToDto() {
        AdminEntity entity = new AdminEntity();
        entity.setUserId(1);
        entity.setUserName("admin");

        AdminDTO dto = AdminMapper.INSTANCE.toAdminDTO(entity);

        assertNotNull(dto);
        assertEquals("admin", dto.getUserName());
    }
}
