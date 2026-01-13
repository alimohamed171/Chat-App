package com.iti.jets.client.network;

import com.iti.jets.common.rmi.IChatService;
import com.iti.jets.common.rmi.IUserService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiManager {
    private static final RmiManager instance = new RmiManager();
    private IUserService userService;
    private IChatService chatService;

    private RmiManager() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            userService = (IUserService) registry.lookup("UserService");
            chatService = (IChatService) registry.lookup("ChatService");


        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Client failed to connect to RMI Registry");
        }
    }

    public static RmiManager getInstance() {
        return instance;
    }

    public IUserService getUserService() {
        return userService;
    }

    public IChatService getChatService(){return chatService;}

}