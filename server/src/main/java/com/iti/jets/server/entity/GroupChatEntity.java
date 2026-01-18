package com.iti.jets.server.entity;

import java.io.Serial;
import java.io.Serializable;

public class GroupChatEntity {

    // @Serial
    // private static final long serialVersionUID = 1L;

    private int groupId;
    private String groupName;
    private String groupPicture;
    private String groupDescription;
    private int adminId;
    private int chatId;

    public GroupChatEntity() {
    }

    public GroupChatEntity(int groupId, String groupName,
                           String groupPicture, String groupDescription,
                           int adminId, int chatId) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.groupPicture = groupPicture;
        this.groupDescription = groupDescription;
        this.adminId = adminId;
        this.chatId = chatId;
    }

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

    @Override
    public String toString() {
        return "GroupChat{" +
                "groupId=" + groupId +
                ", groupName='" + groupName + '\'' +
                ", groupPicture='" + groupPicture + '\'' +
                ", groupDescription='" + groupDescription + '\'' +
                ", adminId=" + adminId +
                ", chatId=" + chatId +
                '}';
    }
}
