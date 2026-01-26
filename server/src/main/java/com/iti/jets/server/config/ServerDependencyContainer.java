package com.iti.jets.server.config;

import com.iti.jets.server.dao.admin.AdminDAO;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.dao.contact.ContactDAO;
import com.iti.jets.server.dao.contact.IContactDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.service.business.AdminBusinessService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.service.business.UserBusinessService;

public final class ServerDependencyContainer {

    private final IUserDAO userDAO;
    private final IContactDAO contactDAO;
    private final IAdminDAO adminDAO;

    private final UserBusinessService userBusinessService;
    private final ContactBusinessService contactBusinessService;
    private final AdminBusinessService adminBusinessService;

    private final RmiConfig rmiConfig;

    public ServerDependencyContainer() {
        // DAOs
        userDAO = new UserDAO();
        contactDAO = new ContactDAO();
        adminDAO = new AdminDAO();

        // Business
        userBusinessService = new UserBusinessService(userDAO);
        contactBusinessService = new ContactBusinessService(contactDAO);
        adminBusinessService = new AdminBusinessService(adminDAO);

        // RMI
        rmiConfig = new RmiConfig(
                userBusinessService,
                contactBusinessService
        );
    }

    public RmiConfig getRmiConfig() {
        return rmiConfig;
    }

    public AdminBusinessService getAdminBusinessService() {
        return adminBusinessService;
    }
}

