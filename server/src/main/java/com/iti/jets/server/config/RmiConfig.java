package com.iti.jets.server.config;

import com.iti.jets.server.dao.contact.ContactDAO;
import com.iti.jets.server.dao.contact.IContactDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.service.business.UserBusinessService;
import com.iti.jets.server.service.rmi.ContactService;
import com.iti.jets.server.service.rmi.UserService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;

public final class RmiConfig {

    public static final int RMI_PORT = 1099;

    public static final String USER_SERVICE_NAME = "UserService";
    public static final String CONTACT_SERVICE_NAME = "ContactService";

    private Registry registry;

    private final UserBusinessService userBusinessService;
    private final ContactBusinessService contactBusinessService;

    public RmiConfig(UserBusinessService userBusinessService,
                     ContactBusinessService contactBusinessService) {
        this.userBusinessService = userBusinessService;
        this.contactBusinessService = contactBusinessService;
    }

    /**
     * Starts the RMI registry and binds all remote services.
     */
    public void start() {
        try {
            registry = createOrGetRegistry();
            bindServices();

            System.out.println("RMI Server started successfully on port " + RMI_PORT);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start RMI server", e);
        }
    }

    /**
     * Creates RMI registry or returns existing one.
     */
    private Registry createOrGetRegistry() throws Exception {
        try {
            return LocateRegistry.createRegistry(RMI_PORT);
        } catch (ExportException e) {
            return LocateRegistry.getRegistry(RMI_PORT);
        }
    }

    /**
     * Binds all RMI services.
     */
    private void bindServices() throws Exception {

        // RMI Services
        UserService userService = new UserService(userBusinessService);
        ContactService contactService = new ContactService(contactBusinessService);

        // Bind
        registry.rebind(USER_SERVICE_NAME, userService);
        registry.rebind(CONTACT_SERVICE_NAME, contactService);
    }
}
