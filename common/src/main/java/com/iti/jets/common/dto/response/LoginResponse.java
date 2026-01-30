package com.iti.jets.common.dto.response;

import com.iti.jets.common.dto.model.UserDTO;

import java.io.Serializable;

public class LoginResponse implements Serializable {
    UserDTO user;
    String sessionId;

    public LoginResponse(UserDTO user, String sessionId) {
        this.user = user;
        this.sessionId = sessionId;
    }
    public LoginResponse() {}

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
