package com.iti.jets.client.network;

import com.iti.jets.common.rmi.server.*;


import javax.rmi.ssl.SslRMIClientSocketFactory;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiManager {
    private static final RmiManager instance = new RmiManager();
    private IUserService userService;
    private IContactService contactService;
    private IChatService chatService;
    private IGroupChatService groupChatService;
    private INotificationService notificationService;

    private RmiManager() {
        try {
//            Path trustStore = Paths.get("rmi-ssl", "clienttruststore.jks").toAbsolutePath();

//            System.setProperty("javax.net.ssl.trustStore", trustStore);
//            System.setProperty("javax.net.ssl.trustStorePassword", "password");

//            Registry registry = LocateRegistry.getRegistry("localhost", 1099, new SslRMIClientSocketFactory());
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            userService = (IUserService) registry.lookup("UserService");
            contactService = (IContactService) registry.lookup("ContactService");
            chatService = (IChatService) registry.lookup("ChatService");
            groupChatService = (IGroupChatService) registry.lookup("GroupChatService");
            notificationService = (INotificationService) registry.lookup("NotificationService");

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

    public IContactService getContactService() {
        return contactService;
    }

    public IChatService getChatService() {
        return chatService;
    }

    public IGroupChatService getGroupChatService() {
        return groupChatService;
    }

    public INotificationService getNotificationServiceService() {
        return notificationService;
    }
}