package com.iti.jets.common.dto.request;

import java.io.Serial;
import java.io.Serializable;

public class LoginRequestDTO implements Serializable {
   @Serial
   private static final long serialVersionUID = 1L;

    private String phoneNumber;
    private String password;
    private boolean rememberMe;

    public LoginRequestDTO() {}

    public LoginRequestDTO(String phoneNumber, String password, boolean rememberMe) {
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.rememberMe = rememberMe;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }

    @Override
    public String toString() {
        return "LoginRequestDTO{" +
                "phoneNumber='" + phoneNumber + '\'' +
                ", password='" + password + '\'' +
                ", rememberMe=" + rememberMe +
                '}';
    }
}
