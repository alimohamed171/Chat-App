package com.iti.jets.server.config;

import com.iti.jets.server.service.business.*;
import com.iti.jets.server.service.rmi.*;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;

public final class RmiConfig {

    public static final int RMI_PORT = 1099;

    public static final String USER_SERVICE_NAME = "UserService";
    public static final String CONTACT_SERVICE_NAME = "ContactService";
    public static final String CHAT_SERVICE_NAME = "ChatService";
    public static final String GROUP_CHAT_SERVICE_NAME = "GroupChatService";
    public static final String NOTIFICATION_SERVICE_NAME = "NotificationService";

    private Registry registry;

    private final UserBusinessService userBusinessService;
    private final ContactBusinessService contactBusinessService;
    private final ChatBusinessService chatBusinessService;
    private final GroupChatBusinessService groupChatBusinessService;
    private final NotificationBusinessService notificationBusinessService;

    public RmiConfig(UserBusinessService userBusinessService,
                     ContactBusinessService contactBusinessService, ChatBusinessService chatBusinessService,
                     GroupChatBusinessService groupChatBusinessService, NotificationBusinessService notificationBusinessService) {
        this.chatBusinessService = chatBusinessService;
        this.userBusinessService = userBusinessService;
        this.contactBusinessService = contactBusinessService;
        this.groupChatBusinessService = groupChatBusinessService;
        this.notificationBusinessService = notificationBusinessService;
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
//            Path trustStore = Paths.get("rmi-ssl", "serverkeystore.jks").toAbsolutePath();
//            System.setProperty("javax.net.ssl.keyStore", trustStore);
//            System.setProperty("javax.net.ssl.keyStorePassword", "password");
//            System.setProperty("javax.net.ssl.trustStore", trustStore);
//            System.setProperty("javax.net.ssl.trustStorePassword", "password");

//            return LocateRegistry.createRegistry(RMI_PORT, new SslRMIClientSocketFactory(), new SslRMIServerSocketFactory());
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
        ContactService contactService = new ContactService(contactBusinessService, notificationBusinessService);
        ChatService chatService = new ChatService(chatBusinessService, notificationBusinessService);
        GroupChatService groupChatService = new GroupChatService(groupChatBusinessService, notificationBusinessService, chatService);
        NotificationService notificationService = new NotificationService(notificationBusinessService);

        // Bind
        registry.rebind(USER_SERVICE_NAME, userService);
        registry.rebind(CONTACT_SERVICE_NAME, contactService);
        registry.rebind(CHAT_SERVICE_NAME, chatService);
        registry.rebind(GROUP_CHAT_SERVICE_NAME, groupChatService);
        registry.rebind(NOTIFICATION_SERVICE_NAME, notificationService);
    }
}
