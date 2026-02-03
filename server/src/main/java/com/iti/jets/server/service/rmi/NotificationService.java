package com.iti.jets.server.service.rmi;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.rmi.server.INotificationService;
import com.iti.jets.server.service.business.NotificationBusinessService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class NotificationService extends UnicastRemoteObject implements INotificationService {

    NotificationBusinessService notificationBusinessService;

    public NotificationService(NotificationBusinessService notificationBusinessService) throws RemoteException {
        this.notificationBusinessService = notificationBusinessService;
    }

    @Override
    public BaseResponse<Void> sendNotification(NotificationDTO notification) throws RemoteException {
        return notificationBusinessService.sendNotificationLogic(notification);
    }

    @Override
    public BaseResponseWithListData<NotificationDTO> getNotifications(int receiverId) throws RemoteException {
        return notificationBusinessService.getNotificationsLogic(receiverId);
    }

    @Override
    public BaseResponse<Void> markAllAsRead(int receiverId) throws RemoteException {
        return notificationBusinessService.markAllAsReadLogic(receiverId);
    }
}
