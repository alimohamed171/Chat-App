package com.iti.jets.server.service.business;

import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.server.dao.notification.INotificationDAO;
import com.iti.jets.server.mapper.NotificationMapper;
import com.iti.jets.server.model.entity.NotificationEntity;
import com.iti.jets.server.util.ResponseFactory;

import java.rmi.RemoteException;
import java.util.List;

public class NotificationBusinessService {

    private final INotificationDAO notificationDao;


    public NotificationBusinessService(INotificationDAO notificationDao) {
        this.notificationDao = notificationDao;
    }

    public BaseResponse<Void> sendNotificationLogic(NotificationDTO notification){
        if(notification == null){
            return ResponseFactory.failureResponse("Notification is required");
        }

        if(notification.getContent() == null){
            return ResponseFactory.failureResponse("Notification content is required");
        }

        System.out.println("1 " + NotificationMapper.INSTANCE.toEntity(notification));
        System.out.println("2 " + notification);

        if(notificationDao.addNotification(NotificationMapper.INSTANCE.toEntity(notification))){
            return ResponseFactory.successResponse(null, "Notification saved successfully");
        }
        return ResponseFactory.failureResponse("Failed to save the notification");
    }

    public BaseResponseWithListData<NotificationDTO> getNotificationsLogic(int receiverId){
        List<NotificationEntity> res = notificationDao.getAllNotification(receiverId);

        return ResponseFactory.successResponseWithListData(NotificationMapper.INSTANCE.toDtoList(res),
                "Notification list retrieved successfully");
    }

    public BaseResponse<Void> markAllAsReadLogic(int receiverId) {
        notificationDao.markAllAsRead(receiverId);
        return ResponseFactory.successResponse(null, "Notification deleted successfully");
    }
}