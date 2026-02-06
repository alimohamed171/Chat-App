package com.iti.jets.server.dao.user;

import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface IUserDAO {

    UserEntity save(UserEntity user);

    Optional<UserEntity> findById(int userId);

    Optional<UserEntity> findByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean delete(int userId);

    boolean updateUserStatus(int userId, UserStatus status);

    boolean updateUserData(UserEntity user);

    List<Integer>getFriendsIdsById(int userId);
}