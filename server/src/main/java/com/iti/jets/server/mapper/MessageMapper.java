package com.iti.jets.server.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.MessageFormatDTO;
import com.iti.jets.server.model.entity.MessageEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface MessageMapper {

    MessageMapper INSTANCE = Mappers.getMapper(MessageMapper.class);

    // Entity → DTO
    @Mapping(source = "messageFormat", target = "messageFormat", qualifiedByName = "stringToFormat")
    MessageDTO toMessageDTO(MessageEntity entity);

    List<MessageDTO> toDtoList(List<MessageEntity> entities);

    // DTO → Entity
    @Mapping(source = "messageFormat", target = "messageFormat", qualifiedByName = "formatToString")
    MessageEntity toMessageEntity(MessageDTO entity);

    // Custom Mapping
    @Named("stringToFormat")
    static MessageFormatDTO stringToFormat(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, MessageFormatDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse messageFormat JSON", e);
        }
    }

    @Named("formatToString")
    static String formatToString(MessageFormatDTO format) {
        if (format == null) {
            return null;
        }
        try {
            return new ObjectMapper().writeValueAsString(format);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize messageFormat to JSON", e);
        }
    }
}
