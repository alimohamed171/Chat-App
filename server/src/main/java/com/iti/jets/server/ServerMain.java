package com.iti.jets.server;

import com.iti.jets.server.service.rmi.ContactService;
import com.iti.jets.server.service.rmi.UserService;
import com.iti.jets.server.dao.ContactRepository;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.service.business.UserBusinessService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {
    public static void main(String[] args) {
        try {
            IUserDAO userDao = new UserDAO();
            UserBusinessService userService = new UserBusinessService(userDao);
            UserService userController = new UserService(userService);

            ContactRepository contactRepo = new ContactRepository();
            ContactBusinessService contactService = new ContactBusinessService(contactRepo);
            ContactService contactController = new ContactService(contactService);

            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("UserService", userController);
            registry.rebind("ContactService", contactController);

            System.out.println("Server is ready with Layered Architecture!");
            Thread.currentThread().join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}