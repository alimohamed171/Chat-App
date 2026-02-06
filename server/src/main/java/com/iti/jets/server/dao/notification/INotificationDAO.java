package com.iti.jets.server.dao.notification;

import com.iti.jets.server.model.entity.NotificationEntity;

import java.util.List;

public interface INotificationDAO {

    boolean addNotification(NotificationEntity notification);

    List<NotificationEntity> getAllNotification(int receiverId);

    void markAllAsRead(int receiverId);
}
