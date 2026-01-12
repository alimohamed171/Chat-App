package com.iti.jets.common.model.dto.request.user;

import java.io.Serializable;

public class UserLoginRequest implements Serializable {

    private String phoneNumber;
    private String passwordHash;

    public UserLoginRequest() {
    }

    public UserLoginRequest(String phoneNumber, String passwordHash) {

        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;

    }


    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }


}
