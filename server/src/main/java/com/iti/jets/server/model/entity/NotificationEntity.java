package com.iti.jets.server.model.entity;

import com.iti.jets.common.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationEntity  {

    private int notificationId;
    private int receiverId;
    private Integer senderId;
    private NotificationType notificationType;
    private String content;
    private LocalDateTime time;

    public NotificationEntity() {
    }

    public NotificationEntity(int notificationId, int receiverId,
                              Integer senderId, NotificationType notificationType,
                              String content, boolean read, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.notificationType = notificationType;
        this.content = content;
        this.time = createdAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "NotificationEntity{" +
                "notificationId=" + notificationId +
                ", receiverId=" + receiverId +
                ", senderId=" + senderId +
                ", notificationType=" + notificationType +
                ", content='" + content + '\'' +
                ", time=" + time +
                '}';
    }
}
