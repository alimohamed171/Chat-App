package com.iti.jets.server.model.dtos;

public class AdminRegisterRequestDTO {

    private String phoneNumber;
    private String userName;
    private String password;
    private String email;

    public AdminRegisterRequestDTO() {}

    public AdminRegisterRequestDTO(String phoneNumber,
                              String userName,
                              String password,
                              String email
                              ) {

        this.phoneNumber = phoneNumber;
        this.userName = userName;
        this.password = password;
        this.email = email;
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

}

