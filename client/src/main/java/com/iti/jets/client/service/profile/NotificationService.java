package com.iti.jets.client.service.profile;

import com.iti.jets.client.network.RmiManager;
import com.iti.jets.client.util.helper.SessionManager;
import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    private static final List<NotificationDTO> notifications = new ArrayList<>();

    public static List<NotificationDTO> getAll() {
        try {
            int userId = SessionManager.getCurrentUser().getUserId();
            BaseResponseWithListData<NotificationDTO> response =
                    RmiManager.getInstance()
                            .getNotificationServiceService()
                            .getNotifications(userId);

            if (response.isSuccess()) {
                notifications.clear();
                if(!response.getData().isEmpty())
                    notifications.addAll(response.getData());
            } else {
                System.err.println("Failed to load notifications: " + response.getMessage());
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        return notifications;
    }

    public static void clear() {
        try {
            int userId = SessionManager.getCurrentUser().getUserId();
            BaseResponse<Void> response =
                    RmiManager.getInstance()
                            .getNotificationServiceService()
                            .markAllAsRead(userId);

            if (response.isSuccess()) {
                notifications.clear();
            } else {
                System.err.println("Failed to clear notifications: " + response.getMessage());
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public static void remove(NotificationDTO n) {
        notifications.remove(n);
    }

    public static boolean hasUnread() {
        return !notifications.isEmpty();
    }
}
