package com.iti.jets.server.entity;

import com.iti.jets.common.enums.NotificationType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class NotificationEntity  {

    // @Serial
    // private static final long serialVersionUID = 1L;

    private int notificationId;
    private int receiverId;
    private Integer senderId;
    private NotificationType notificationType;
    private String content;
    private Integer messageId;
    private boolean read;
    private LocalDateTime createdAt;

    public NotificationEntity() {
    }

    public NotificationEntity(int notificationId, int receiverId,
                              Integer senderId, NotificationType notificationType,
                              String content, Integer messageId,
                              boolean read, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.notificationType = notificationType;
        this.content = content;
        this.messageId = messageId;
        this.read = read;
        this.createdAt = createdAt;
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

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "notificationId=" + notificationId +
                ", receiverId=" + receiverId +
                ", senderId=" + senderId +
                ", notificationType=" + notificationType +
                ", content='" + content + '\'' +
                ", messageId=" + messageId +
                ", read=" + read +
                ", createdAt=" + createdAt +
                '}';
    }
}
