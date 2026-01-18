package com.iti.jets.server.entity;


import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;

import java.time.LocalDate;

public class UserEntity {

    // @Serial
    // private static final long serialVersionUID = 1L;

    // ===== Fields =====
    private int userId;
    private String phoneNumber;
    private String userName;
    private String passwordHash;
    private String email;
    private Gender gender;
    private String country;
    private LocalDate dateOfBirth;
    private String bio;
    private String profilePicturePath;  // updated from byte[] to String
    private UserStatus userStatus = UserStatus.AVAILABLE;
    private boolean appearOffline = false;
    private boolean chatbotEnabled = false;

    // ===== Constructors =====

    public UserEntity() {
        // No-args constructor for RMI/serialization
    }

    public UserEntity(int userId,
                      String phoneNumber,
                      String userName,
                      String passwordHash,
                      String email,
                      Gender gender,
                      String country,
                      LocalDate dateOfBirth,
                      String bio,
                      String profilePicturePath,
                      UserStatus userStatus,
                      boolean appearOffline,
                      boolean chatbotEnabled) {

        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.passwordHash = passwordHash;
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

    // ===== Getters & Setters =====

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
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

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(UserStatus userStatus) {
        this.userStatus = userStatus;
    }

    public boolean isAppearOffline() {
        return appearOffline;
    }

    public void setAppearOffline(boolean appearOffline) {
        this.appearOffline = appearOffline;
    }

    public boolean isChatbotEnabled() {
        return chatbotEnabled;
    }

    public void setChatbotEnabled(boolean chatbotEnabled) {
        this.chatbotEnabled = chatbotEnabled;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", userName='" + userName + '\'' +
                ", passwordHash='" + passwordHash + '\'' +
                ", email='" + email + '\'' +
                ", gender=" + gender +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", bio='" + bio + '\'' +
                ", profilePicturePath='" + profilePicturePath + '\'' +
                ", userStatus=" + userStatus +
                ", appearOffline=" + appearOffline +
                ", chatbotEnabled=" + chatbotEnabled +
                '}';
    }
}

