package com.iti.jets.common.model.dto;

import java.io.Serializable;

public class UserRegistrationResponse implements Serializable {

    //@Serial
    //private static final long serialVersionUID = 1L;
    private final boolean success;
    private final String message;
    private final int userId;

    public UserRegistrationResponse(boolean success, String message, int userId) {
        this.success = success;
        this.message = message;
        this.userId = userId;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public int getUserId() { return userId; }
}
