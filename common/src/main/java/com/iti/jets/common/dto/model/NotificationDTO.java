package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.NotificationType;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class NotificationDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int receiverId;
    private Integer senderId;
    private NotificationType notificationType;
    private String content;
    private LocalDateTime time;

    public NotificationDTO() {
    }

    public NotificationDTO(int receiverId, Integer senderId, NotificationType type, String content, boolean read, LocalDateTime time) {
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.notificationType = type;
        this.content = content;
        this.time = time;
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
        return "NotificationDTO{" +
                "receiverId=" + receiverId +
                ", senderId=" + senderId +
                ", notificationType=" + notificationType +
                ", content='" + content + '\'' +
                ", time=" + time +
                '}';
    }
}
