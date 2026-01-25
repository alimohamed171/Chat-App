package com.iti.jets.server.dao.admin;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.model.entity.UserEntity;

import java.util.HashMap;

public interface IAdminDAO {
    public HashMap<Countries, Integer> getCountriesStats();
    public HashMap<UserStatus, Integer> getOnlineStats();
    public HashMap<Gender, Integer> getGenderStats();
    public UserEntity saveWithoutPassword(UserEntity user);
}
