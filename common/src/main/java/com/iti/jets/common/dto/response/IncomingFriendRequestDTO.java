package com.iti.jets.common.dto.response;

import java.io.Serializable;

public class IncomingFriendRequestDTO implements Serializable {

    private int senderId;
    private String senderName;
    private String senderPhone;
    private String profilePicturePath;

    public IncomingFriendRequestDTO() {}

    public IncomingFriendRequestDTO(int senderId, String senderName, String senderPhone, String profileImageUrl) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.profilePicturePath = profileImageUrl;
    }

    public int getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public String getProfileImageUrl() {
        return profilePicturePath;
    }

}
