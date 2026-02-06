package com.iti.jets.common.dto.request;

import java.io.Serial;
import java.io.Serializable;

public class UpdateUserDataRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int userId;
    private String displayName;
    private String bio;
    private String profilePicturePath;

    public UpdateUserDataRequestDTO(int userId, String displayName, String bio, String profilePicturePath) {
        this.userId = userId;
        this.displayName = displayName;
        this.bio = bio;
        this.profilePicturePath = profilePicturePath;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public void setProfilePicturePath(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    @Override
    public String toString() {
        return "UpdateUserDataRequestDTO{" +
                "userId=" + userId +
                ", displayName='" + displayName + '\'' +
                ", bio='" + bio + '\'' +
                ", profilePicturePath='" + profilePicturePath + '\'' +
                '}';
    }
}
