package com.iti.jets.server.dao.user;

import com.iti.jets.common.model.dto.request.user.UserLoginRequest;
import com.iti.jets.server.entity.UserEntity;

import java.util.Optional;

public interface IUserDAO {

    UserEntity save(UserEntity user);

    Optional<UserEntity> login(UserLoginRequest request);

    Optional<UserEntity> getUserById(int userId);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}
