package com.iti.jets.common.model.dto.contacts;

import com.iti.jets.common.enums.Gender;
import com.iti.jets.common.enums.UserStatus;

import java.io.Serializable;
import java.time.LocalDate;

public class FriendDto implements Serializable {
    private int userId;
    private String phoneNumber;
    private String userName;
    private String email;
    private Gender gender;
    private String country;
    private LocalDate dateOfBirth;
    private String bio;
    private String profilePicturePath;
    private UserStatus userStatus = UserStatus.AVAILABLE;
    private String category;


    public int getUserId() {
        return userId;
    }
    public FriendDto(){}

    public FriendDto(int userId, String phoneNumber, String userName, String email, Gender gender, String country, LocalDate dateOfBirth, String profilePicturePath, String bio, UserStatus userStatus, String category) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.email = email;
        this.gender = gender;
        this.country = country;
        this.dateOfBirth = dateOfBirth;
        this.profilePicturePath = profilePicturePath;
        this.bio = bio;
        this.userStatus = userStatus;
        this.category = category;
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

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(UserStatus userStatus) {
        this.userStatus = userStatus;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public void setProfilePicturePath(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "FriendDto{" +
                "userId=" + userId +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", gender=" + gender +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", bio='" + bio + '\'' +
                ", profilePicturePath='" + profilePicturePath + '\'' +
                ", userStatus=" + userStatus +
                ", category='" + category + '\'' +
                '}';
    }

    public String getCategory() {
        return category;
    }
}
