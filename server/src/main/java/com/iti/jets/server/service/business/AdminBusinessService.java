package com.iti.jets.server.service.business;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;
import com.iti.jets.server.dao.admin.IAdminDAO;

import java.util.HashMap;

public class AdminBusinessService {
    private final IAdminDAO adminDao;
    AdminBusinessService(IAdminDAO adminDao)
    {
        this.adminDao = adminDao;
    }
    public HashMap<Countries, Integer> getCountriesStats()
    {
        return adminDao.getCountriesStats();
    }
    public HashMap<Gender, Integer> getGenderStats() {
        return adminDao.getGenderStats();
    }
    public HashMap<UserStatus, Integer> getOnlineStats() {
            return adminDao.getOnlineStats();
    }
}
