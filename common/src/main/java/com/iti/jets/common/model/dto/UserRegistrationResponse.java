package com.iti.jets.common.model.dto;

import java.io.Serializable;

public class UserRegistrationResponse implements Serializable {

    //@Serial
    //private static final long serialVersionUID = 1L;
    private boolean success;
    private String message;
    private int userId;

    public UserRegistrationResponse(boolean success, String message, int userId) {
        this.success = success;
        this.message = message;
        this.userId = userId;
    }
    public void setMessage(String message) {this.message = message;}
    public void setSuccess(boolean success) {this.success = success;}
    public void setUserId(int userId) {this.userId = userId;}


    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getUserId() { return userId; }
}
