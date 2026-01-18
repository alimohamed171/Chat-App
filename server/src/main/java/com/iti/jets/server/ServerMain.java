package com.iti.jets.server;

import com.iti.jets.server.controller.ContactController;
import com.iti.jets.server.controller.UserController;
import com.iti.jets.server.dao.ContactRepository;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.service.ContactService;
import com.iti.jets.server.service.UserService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {
    public static void main(String[] args) {
        try {
            IUserDAO userDao = new UserDAO();
            UserService userService = new UserService(userDao);
            UserController userController = new UserController(userService);

            ContactRepository contactRepo = new ContactRepository();
            ContactService contactService = new ContactService(contactRepo);
            ContactController contactController = new ContactController(contactService);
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