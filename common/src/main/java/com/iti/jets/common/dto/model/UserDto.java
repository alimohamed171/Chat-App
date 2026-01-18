package com.iti.jets.common.dto.model;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

public class UserDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int userId;
    private String phoneNumber;
    private String userName;
    private String email;
    private Gender gender;
    private Countries country = Countries.EGYPT;
    private LocalDate dateOfBirth;
    private String bio;
    private String profilePicturePath;
    private UserStatus userStatus = UserStatus.AVAILABLE;
    private boolean appearOffline = false;
    private boolean chatbotEnabled = false;

    public UserDto() {
    }

    public UserDto(int userId,
                   String phoneNumber,
                   String userName,
                   String email,
                   Gender gender,
                   Countries country,
                   LocalDate dateOfBirth,
                   String bio,
                   String profilePicturePath,
                   UserStatus userStatus,
                   boolean appearOffline,
                   boolean chatbotEnabled) {

        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.email = email;
        this.gender = gender;
        this.country = country;
        this.dateOfBirth = dateOfBirth;
        this.bio = bio;
        this.profilePicturePath = profilePicturePath;
        this.userStatus = userStatus;
        this.appearOffline = appearOffline;
        this.chatbotEnabled = chatbotEnabled;
    }

    public int getUserId() {
        return userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public Gender getGender() {
        return gender;
    }

    public Countries getCountry() {
        return country;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getBio() {
        return bio;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public boolean isAppearOffline() {
        return appearOffline;
    }

    public boolean isChatbotEnabled() {
        return chatbotEnabled;
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "userId=" + userId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", gender=" + gender +
                ", country=" + country +
                ", dateOfBirth=" + dateOfBirth +
                ", bio='" + bio + '\'' +
                ", profilePicturePath='" + profilePicturePath + '\'' +
                ", userStatus=" + userStatus +
                ", appearOffline=" + appearOffline +
                ", chatbotEnabled=" + chatbotEnabled +
                '}';
    }
}

