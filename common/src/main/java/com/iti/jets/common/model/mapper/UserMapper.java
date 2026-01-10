package com.iti.jets.common.model.mapper;

import com.iti.jets.common.model.dto.UserRegistrationRequest;
import com.iti.jets.common.model.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.io.File;

@Mapper
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);


    User toUser(UserRegistrationRequest dto);

    default String map(File file) {
        return file != null ? file.getAbsolutePath() : null;
    }
}
