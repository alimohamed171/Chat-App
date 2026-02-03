package com.iti.jets.server.config;

import com.iti.jets.server.dao.admin.AdminDAO;
import com.iti.jets.server.dao.admin.IAdminDAO;
import com.iti.jets.server.dao.chat.ChatDAO;
import com.iti.jets.server.dao.chat.IChatDAO;
import com.iti.jets.server.dao.contact.ContactDAO;
import com.iti.jets.server.dao.contact.IContactDAO;
import com.iti.jets.server.dao.group.GroupChatDAO;
import com.iti.jets.server.dao.group.IGroupChatDAO;
import com.iti.jets.server.dao.notification.INotificationDAO;
import com.iti.jets.server.dao.notification.NotificationDAO;
import com.iti.jets.server.dao.user.IUserDAO;
import com.iti.jets.server.dao.user.UserDAO;
import com.iti.jets.server.dao.userSession.IUserSessionDAO;
import com.iti.jets.server.dao.userSession.UserSessionDAO;
import com.iti.jets.server.service.business.*;

public final class ServerDependencyContainer {

    private final IUserDAO userDAO;
    private final IContactDAO contactDAO;
    private final IAdminDAO adminDAO;
    private final IChatDAO chatDAO;
    private final IGroupChatDAO groupChatDAO;
    private final IUserSessionDAO userSessionDAO;
    private final INotificationDAO notificationDao;

    private final UserBusinessService userBusinessService;
    private final ContactBusinessService contactBusinessService;
    private final AdminBusinessService adminBusinessService;
    private final ChatBusinessService chatBusinessService;
    private final GroupChatBusinessService groupChatBusinessService;
    private final NotificationBusinessService notificationBusinessService;

    private final RmiConfig rmiConfig;

    public ServerDependencyContainer() {
        // DAOs
        userDAO = new UserDAO();
        contactDAO = new ContactDAO();
        adminDAO = new AdminDAO();
        chatDAO = new ChatDAO();
        groupChatDAO = new GroupChatDAO();
        userSessionDAO = new UserSessionDAO();
        notificationDao = new NotificationDAO();

        // Business
        userBusinessService = new UserBusinessService(userDAO, userSessionDAO);
        contactBusinessService = new ContactBusinessService(contactDAO, userDAO);
        adminBusinessService = new AdminBusinessService(adminDAO);
        chatBusinessService = new ChatBusinessService(chatDAO);
        groupChatBusinessService = new GroupChatBusinessService(groupChatDAO, chatDAO, userDAO);
        notificationBusinessService = new NotificationBusinessService(notificationDao);

        // RMI
        rmiConfig = new RmiConfig(
                userBusinessService,
                contactBusinessService,
                chatBusinessService,
                groupChatBusinessService,
                notificationBusinessService
        );
    }

    public RmiConfig getRmiConfig() {
        return rmiConfig;
    }

    public AdminBusinessService getAdminBusinessService() {
        return adminBusinessService;
    }
}

