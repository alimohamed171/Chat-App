package com.iti.jets.common.dto.response;

import com.iti.jets.common.dto.model.UserDTO;

import java.io.Serial;
import java.io.Serializable;

public class ChatContactDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private UserDTO user;
    private String category;

    public ChatContactDTO(UserDTO user, String category) {
        this.user = user;
        this.category = category;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "ChatContactDTO{" +
                "user=" + user +
                ", category='" + category + '\'' +
                '}';
    }
}
