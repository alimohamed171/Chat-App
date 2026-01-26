package com.iti.jets.server.model.entity;


public class AdminEntity {
    private int userId;
    private String phoneNumber;
    private String userName;
    private String passwordHash;
    private String email;
    private boolean first_time;

    public AdminEntity() {}
    public AdminEntity(int userId, String phoneNumber, String userName, String email, String passwordHash, boolean first_time) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.first_time = first_time;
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public boolean isFirst_time() {
        return first_time;
    }

    public void setFirst_time(boolean first_time) {
        this.first_time = first_time;
    }

}
