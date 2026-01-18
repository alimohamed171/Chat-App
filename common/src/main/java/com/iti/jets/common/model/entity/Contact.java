package com.iti.jets.common.model.entity;

import com.iti.jets.common.enums.InvitationStatus;

import java.io.Serial;
import java.io.Serializable;

public class Contact implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int ownerId;
    private int contactUserId;
    private InvitationStatus invitationStatus;
    private String category;
    private boolean blocked;

    public Contact() {
    }

    public Contact(int ownerId, int contactUserId,
                   InvitationStatus invitationStatus,
                   String category, boolean blocked) {
        this.ownerId = ownerId;
        this.contactUserId = contactUserId;
        this.invitationStatus = invitationStatus;
        this.category = category;
        this.blocked = blocked;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public int getContactUserId() {
        return contactUserId;
    }

    public void setContactUserId(int contactUserId) {
        this.contactUserId = contactUserId;
    }

    public InvitationStatus getInvitationStatus() {
        return invitationStatus;
    }

    public void setInvitationStatus(InvitationStatus invitationStatus) {
        this.invitationStatus = invitationStatus;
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

    @Override
    public String toString() {
        return "Contact{" +
                "ownerId=" + ownerId +
                ", contactUserId=" + contactUserId +
                ", invitationStatus=" + invitationStatus +
                ", category='" + category + '\'' +
                ", blocked=" + blocked +
                '}';
    }
}
