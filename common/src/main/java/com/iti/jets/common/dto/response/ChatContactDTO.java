package com.iti.jets.common.dto.response;

import java.io.Serial;
import java.io.Serializable;

public class ChatContactDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int userId;
    private String userName;
    private String phoneNumber;
    private String userStatus;
    private boolean appearOffline;
    private String category;
    private String profilePicturePath;

    public ChatContactDTO(int userId, String userName, String phoneNumber, String userStatus, boolean appearOffline, String category, String profilePicturePath) {
        this.userId = userId;
        this.userName = userName;
        this.phoneNumber = phoneNumber;
        this.userStatus = userStatus;
        this.appearOffline = appearOffline;
        this.category = category;
        this.profilePicturePath = profilePicturePath;
    }

    public ChatContactDTO() {
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }


    public String getPhoneNumber() {
        return phoneNumber;
    }


    public String getUserStatus() {
        return userStatus;
    }


    public boolean isAppearOffline() {
        return appearOffline;
    }


    public String getCategory() {
        return category;
    }


    public String getProfilePicturePath() {
        return profilePicturePath;
    }

}
