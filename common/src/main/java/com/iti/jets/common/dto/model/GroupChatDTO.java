package com.iti.jets.common.dto.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class GroupChatDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private int groupId;
    private String groupName;
    private String groupPicture;
    private String groupDescription;
    private int adminId;
    private int chatId;
    private String lastMessageContent;
    private LocalDateTime lastMessageTime;
    private String lastMessageType;
    private boolean isLastMessageSeen;
    public GroupChatDTO() {
    }

    public GroupChatDTO(int groupId, String groupName, String groupPicture, String groupDescription, int adminId, int chatId, String lastMessageContent, LocalDateTime lastMessageTime, String lastMessageType, boolean isLastMessageSeen) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.groupPicture = groupPicture;
        this.groupDescription = groupDescription;
        this.adminId = adminId;
        this.chatId = chatId;
        this.lastMessageContent = lastMessageContent;
        this.lastMessageTime = lastMessageTime;
        this.lastMessageType = lastMessageType;
        this.isLastMessageSeen = isLastMessageSeen;
    }

    // Getters and Setters
    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupPicture() {
        return groupPicture;
    }

    public void setGroupPicture(String groupPicture) {
        this.groupPicture = groupPicture;
    }

    public String getGroupDescription() {
        return groupDescription;
    }

    public void setGroupDescription(String groupDescription) {
        this.groupDescription = groupDescription;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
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
        return "GroupChatDTO{" +
                "groupId=" + groupId +
                ", groupName='" + groupName + '\'' +
                ", groupPicture='" + groupPicture + '\'' +
                ", groupDescription='" + groupDescription + '\'' +
                ", adminId=" + adminId +
                ", chatId=" + chatId +
                ", lastMessageContent='" + lastMessageContent + '\'' +
                ", lastMessageTime=" + lastMessageTime +
                ", lastMessageType='" + lastMessageType + '\'' +
                ", isLastMessageSeen=" + isLastMessageSeen +
                '}';
    }
}