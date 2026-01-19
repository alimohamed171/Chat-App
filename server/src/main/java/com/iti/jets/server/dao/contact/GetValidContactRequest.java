package com.iti.jets.server.dao.contact;

public class GetValidContactRequest {
    int ownerId;
    String phoneNumber;

    public GetValidContactRequest() {}

    public GetValidContactRequest(int ownerId, String phoneNumber) {
        this.ownerId = ownerId;
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }
}
