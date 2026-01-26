package com.iti.jets.server.dao.admin;

import com.iti.jets.server.model.entity.UserEntity;

import java.util.List;

public interface IAdminDAO {
    List<UserEntity> findAllUsers();

}
