package com.iti.jets.server.service.business;

import com.iti.jets.server.dao.admin.IAdminDAO;

public class AdminBusinessService {
    private final IAdminDAO adminDao;
    AdminBusinessService(IAdminDAO adminDao)
    {
        this.adminDao = adminDao;
    }
}
