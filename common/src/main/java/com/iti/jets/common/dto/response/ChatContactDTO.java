package com.iti.jets.common.dto.response;

import com.iti.jets.common.dto.model.UserDTO;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

public class ChatContactDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UserDTO user;
    private String category;

    private String lastMessageContent;
    private LocalDateTime lastMessageTime;
    private String lastMessageType;
    private boolean isLastMessageSeen;

    public ChatContactDTO(UserDTO user, String category) {
        this.user = user;
        this.category = category;
    }

    public ChatContactDTO(UserDTO user, String category, String lastMessageContent, LocalDateTime lastMessageTime, String lastMessageType, boolean isLastMessageSeen) {
        this.user = user;
        this.category = category;
        this.lastMessageContent = lastMessageContent;
        this.lastMessageTime = lastMessageTime;
        this.lastMessageType = lastMessageType;
        this.isLastMessageSeen = isLastMessageSeen;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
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


    @Override
    public String toString() {
        return "ChatContactDTO{" +
                "user=" + user +
                ", category='" + category + '\'' +
                ", lastMessageContent='" + lastMessageContent + '\'' +
                ", lastMessageTime=" + lastMessageTime +
                ", lastMessageType='" + lastMessageType + '\'' +
                ", isLastMessageSeen=" + isLastMessageSeen +
                '}';
    }
}
