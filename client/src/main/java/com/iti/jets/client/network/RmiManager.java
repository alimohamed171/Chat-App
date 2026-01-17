package com.iti.jets.client.network;

import com.iti.jets.common.rmi.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiManager {

    private static RmiManager instance;

    private IUserService userService;
    private IContactService contactService;
    private IServerManager serverManager;
    private boolean connected = false;

    private RmiManager() {
        // Do NOT connect here
    }

    public static synchronized RmiManager getInstance() {
        if (instance == null) {
            instance = new RmiManager();
        }
        return instance;
    }

    private synchronized void connect() throws Exception {
        if (connected) return;

        Registry registry = LocateRegistry.getRegistry("localhost", 1099);

        userService = (IUserService) registry.lookup("UserService");
        contactService = (IContactService) registry.lookup("ContactService");
        serverManager = (IServerManager) registry.lookup("ServerManager");

        // Register this client for callbacks
        ClientCallback callback = new ClientCallback();
        serverManager.registerClient(callback);

        connected = true;
        System.out.println("Connected to RMI server and registered for callbacks");
    }

    public IUserService getUserService() throws Exception {
        if (!connected) connect();
        return userService;
    }

    public IContactService getContactService() throws Exception {
        if (!connected) connect();
        return contactService;
    }

    public IServerManager getServerManager() throws Exception {
        if (!connected) connect();
        return serverManager;
    }
}
