package com.iti.jets.server.entity;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class ServerAnnouncementEntity {

    // @Serial
    // private static final long serialVersionUID = 1L;

    private int announcementId;
    private int adminId;
    private String title;
    private String messageContent;
    private LocalDateTime createdAt;

    public ServerAnnouncementEntity() {
    }

    public ServerAnnouncementEntity(int announcementId, int adminId,
                                    String title, String messageContent,
                                    LocalDateTime createdAt) {
        this.announcementId = announcementId;
        this.adminId = adminId;
        this.title = title;
        this.messageContent = messageContent;
        this.createdAt = createdAt;
    }

    public int getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(int announcementId) {
        this.announcementId = announcementId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ServerAnnouncement{" +
                "announcementId=" + announcementId +
                ", adminId=" + adminId +
                ", title='" + title + '\'' +
                ", messageContent='" + messageContent + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
