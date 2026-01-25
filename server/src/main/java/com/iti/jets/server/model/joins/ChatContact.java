package com.iti.jets.server.model.joins;


import com.iti.jets.server.model.entity.UserEntity;

import java.security.Timestamp;
import java.time.LocalDateTime;

public class ChatContact {
    private UserEntity user;
    private String category;
    private String lastMessageContent;
    private LocalDateTime lastMessageTime;
    private String lastMessageType;
    private boolean isLastMessageSeen;

    public ChatContact() {
    }

    public ChatContact(UserEntity user, String category, String lastMessageContent, LocalDateTime lastMessageTime, String lastMessageType, boolean isLastMessageSeen) {
        this.user = user;
        this.category = category;
        this.lastMessageContent = lastMessageContent;
        this.lastMessageTime = lastMessageTime;
        this.lastMessageType = lastMessageType;
        this.isLastMessageSeen = isLastMessageSeen;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLastMessageContent() {
        return lastMessageContent;
    }

    public void setLastMessageContent(String lastMessageContent) {
        this.lastMessageContent = lastMessageContent;
    }

    public LocalDateTime getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(LocalDateTime lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public String getLastMessageType() {
        return lastMessageType;
    }

    public void setLastMessageType(String lastMessageType) {
        this.lastMessageType = lastMessageType;
    }

    public boolean isLastMessageSeen() {
        return isLastMessageSeen;
    }

    public void setLastMessageSeen(boolean lastMessageSeen) {
        isLastMessageSeen = lastMessageSeen;
    }
}

