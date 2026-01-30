package com.iti.jets.server.config;

import com.iti.jets.server.dao.chat.ChatDAO;
import com.iti.jets.server.dao.chat.IChatDAO;
import com.iti.jets.server.dao.contact.ContactDAO;
import com.iti.jets.server.dao.contact.IContactDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.service.business.ChatBusinessService;
import com.iti.jets.server.service.business.ContactBusinessService;
import com.iti.jets.server.service.business.UserBusinessService;
import com.iti.jets.server.service.rmi.ChatService;
import com.iti.jets.server.service.rmi.ContactService;
import com.iti.jets.server.service.rmi.UserService;

import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;

public final class RmiConfig {

    public static final int RMI_PORT = 1099;

    public static final String USER_SERVICE_NAME = "UserService";
    public static final String CONTACT_SERVICE_NAME = "ContactService";
    public static final String CHAT_SERVICE_NAME = "ChatService";

    private Registry registry;

    private final UserBusinessService userBusinessService;
    private final ContactBusinessService contactBusinessService;
    private final ChatBusinessService chatBusinessService;

    public RmiConfig(UserBusinessService userBusinessService,
                     ContactBusinessService contactBusinessService, ChatBusinessService chatBusinessService) {
        this.chatBusinessService = chatBusinessService;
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
            System.setProperty("javax.net.ssl.keyStore", "rmi-ssl/serverkeystore.jks");
            System.setProperty("javax.net.ssl.keyStorePassword", "password");
            System.setProperty("javax.net.ssl.trustStore", "rmi-ssl/serverkeystore.jks");
            System.setProperty("javax.net.ssl.trustStorePassword", "password");

            return LocateRegistry.createRegistry(RMI_PORT, new SslRMIClientSocketFactory(), new SslRMIServerSocketFactory());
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
        ChatService chatService = new ChatService(chatBusinessService);

        // Bind
        registry.rebind(USER_SERVICE_NAME, userService);
        registry.rebind(CONTACT_SERVICE_NAME, contactService);
        registry.rebind(CHAT_SERVICE_NAME, chatService);
    }
}
