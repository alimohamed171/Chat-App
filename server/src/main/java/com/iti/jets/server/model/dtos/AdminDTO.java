package com.iti.jets.server.model.dtos;

public class AdminDTO {

    private int userId;
    private String phoneNumber;
    private String userName;
    private String email;


    public AdminDTO() {
    }

    public AdminDTO(int userId,
                   String phoneNumber,
                   String userName,
                   String email
                   ) {

        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.email = email;
    }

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}

