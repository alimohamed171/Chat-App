package com.iti.jets.common.model.dto.contacts;

import java.io.Serial;
import java.io.Serializable;

public class GetValidContactResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    int userId;
    private int ownerId;
    private int contactUserId;
    private String phoneNumber;
    private String invitationStatus;

    public GetValidContactResponse() {
    }

    public GetValidContactResponse(int userId, int ownerId, int contactUserId,
                                   String invitationStatus,
                                   String phoneNumber) {
        this.userId = userId;
        this.ownerId = ownerId;
        this.contactUserId = contactUserId;
        this.invitationStatus = invitationStatus;
        this.phoneNumber = phoneNumber;


    }
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public String getInvitationStatus() {
        return invitationStatus;
    }

    public void setInvitationStatus(String invitationStatus) {
        this.invitationStatus = invitationStatus;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "Contact{" +
                "userId=" + userId +
                ", ownerId=" + ownerId +
                ", contactUserId=" + contactUserId +
                ", invitationStatus=" + invitationStatus +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
