package com.iti.jets.common.dto.request;

import com.iti.jets.common.enums.Countries;
import com.iti.jets.common.enums.Gender;

import java.io.File;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

public class RegisterRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String phoneNumber;
    private String userName;
    private String password;
    private String email;
    private Gender gender;
    private Countries country;
    private LocalDate dateOfBirth;
    private String bio;
    private String profilePicturePath;
    private File profilePictureFile;

    public RegisterRequestDTO() {}

    public RegisterRequestDTO(String phoneNumber,
                              String userName,
                              String password,
                              String email,
                              Gender gender,
                              Countries country,
                              LocalDate dateOfBirth,
                              String bio,
                              String profilePicturePath,
                              File profilePictureFile) {

        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.password = password;
        this.email = email;
        this.gender = gender;
        this.country = country;
        this.dateOfBirth = dateOfBirth;
        this.bio = bio;
        this.profilePicturePath = profilePicturePath;
        this.profilePictureFile = profilePictureFile;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Countries getCountry() {
        return country;
    }

    public void setCountry(Countries country) {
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

    public void setProfilePicture(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public File getProfilePictureFile() {
        return profilePictureFile;
    }

    public void setProfilePictureFile(File profilePictureFile) {
        this.profilePictureFile = profilePictureFile;
    }

    @Override
    public String toString() {
        return "RegisterRequestDTO{" +
                "phoneNumber='" + phoneNumber + '\'' +
                ", userName='" + userName + '\'' +
                ", password='" + password + '\'' +
                ", email='" + email + '\'' +
                ", gender=" + gender +
                ", country='" + country + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", bio='" + bio + '\'' +
                ", profilePicturePath='" + profilePicturePath + '\'' +
                ", profilePictureFile=" + profilePictureFile +
                '}';
    }
}
