package com.iti.jets.common.model.dto.request.user;

import com.iti.jets.common.enums.Gender;

import java.io.File;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

public class UserRegistrationRequest implements Serializable {

    //@Serial
    //private static final long serialVersionUID = 1L;
    private String phoneNumber;
    private String userName;
    private String passwordHash;
    private String email;
    private Gender gender;
    private String country;
    private LocalDate dateOfBirth;
    private String bio;
    private String profilePicturePath;
    private File profilePictureFile;




    public UserRegistrationRequest() {
    }

    public UserRegistrationRequest(String phoneNumber,
                                   String userName,
                                   String passwordHash,
                                   String email,
                                   Gender gender,
                                   String country,
                                   LocalDate dateOfBirth,
                                   String bio,
                                   String profilePicturePath,
                                   File profilePictureFile) {

        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.passwordHash = passwordHash;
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
    public void setProfilePicture(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }
    public File getProfilePictureFile() {
        return profilePictureFile;
    }
    public void setProfilePictureFile(File profilePictureFile) {
        this.profilePictureFile = profilePictureFile;
    }
}
