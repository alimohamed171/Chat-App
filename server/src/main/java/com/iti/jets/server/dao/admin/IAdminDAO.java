package com.iti.jets.server.dao.admin;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.entity.AdminEntity;
import com.iti.jets.server.model.entity.UserEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface IAdminDAO {
    public HashMap<Countries, Integer> getCountriesStats();
    public HashMap<UserStatus, Integer> getOnlineStats();
    public HashMap<Gender, Integer> getGenderStats();
    public UserEntity saveUserWithoutPassword(UserEntity user);
    public AdminEntity saveAdmin(AdminEntity admin);
    public boolean existsByPhoneNumber(String number);
    public boolean existsByEmail(String email);
    public Optional<AdminEntity> findByPhoneNumber(String phoneNumber);
    List<UserEntity> findAllUsers();
    boolean updatePassword(int adminId, String newPasswordHash);
}
