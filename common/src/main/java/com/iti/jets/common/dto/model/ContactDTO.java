package com.iti.jets.common.dto.model;

import java.io.Serial;
import java.io.Serializable;

public class ContactDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UserDTO user;
    private String category;
    private boolean blocked;
    private String invitationStatus;

    public ContactDTO() {}

    public ContactDTO(UserDTO user,
                      String category,
                      boolean blocked,
                      String invitationStatus) {
        this.user = user;
        this.category = category;
        this.blocked = blocked;
        this.invitationStatus = invitationStatus;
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

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public String getInvitationStatus() {
        return invitationStatus;
    }

    public void setInvitationStatus(String invitationStatus) {
        this.invitationStatus = invitationStatus;
    }

    @Override
    public String toString() {
        return "ContactDto{" +
                "user=" + user +
                ", category='" + category + '\'' +
                ", blocked=" + blocked +
                ", invitationStatus='" + invitationStatus + '\'' +
                '}';
    }
}
