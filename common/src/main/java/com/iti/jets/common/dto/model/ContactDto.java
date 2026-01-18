package com.iti.jets.common.dto.model;

import java.io.Serial;
import java.io.Serializable;

public class ContactDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UserDto user;
    private String category;
    private boolean blocked;
    private String invitationStatus;

    public ContactDto() {}

    public ContactDto(UserDto user,
                      String category,
                      boolean blocked,
                      String invitationStatus) {
        this.user = user;
        this.category = category;
        this.blocked = blocked;
        this.invitationStatus = invitationStatus;
    }

    public UserDto getUser() {
        return user;
    }

    public String getCategory() {
        return category;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public String getInvitationStatus() {
        return invitationStatus;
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
