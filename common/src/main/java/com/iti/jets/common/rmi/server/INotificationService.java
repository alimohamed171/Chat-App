package com.iti.jets.common.rmi.server;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface INotificationService extends Remote {
    BaseResponse<Void> sendNotification(NotificationDTO notification) throws RemoteException;

    BaseResponseWithListData<NotificationDTO> getNotifications(int receiverId) throws RemoteException;

    BaseResponse<Void> markAllAsRead(int receiverId) throws RemoteException;
}
