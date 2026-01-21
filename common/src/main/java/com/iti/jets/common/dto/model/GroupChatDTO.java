package com.iti.jets.common.dto.model;

import java.io.Serial;
import java.io.Serializable;

public class GroupChatDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int groupId;
    private String groupName;
    private String groupPicture;
    private String groupDescription;
    private UserDTO adminUser;
    private int memberCount;

    public GroupChatDTO() {}

    public GroupChatDTO(int groupId,
                        String groupName,
                        String groupPicture,
                        String groupDescription,
                        UserDTO adminUser,
                        int memberCount) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.groupPicture = groupPicture;
        this.groupDescription = groupDescription;
        this.adminUser = adminUser;
        this.memberCount = memberCount;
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

    public UserDTO getAdminUser() {
        return adminUser;
    }

    public void setAdminUser(UserDTO adminUser) {
        this.adminUser = adminUser;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    @Override
    public String toString() {
        return "GroupChatDTO{" +
                "groupId=" + groupId +
                ", groupName='" + groupName + '\'' +
                ", groupPicture='" + groupPicture + '\'' +
                ", groupDescription='" + groupDescription + '\'' +
                ", adminUser=" + adminUser +
                ", memberCount=" + memberCount +
                '}';
    }
}
