package com.iti.jets.common.model.dto.contacts;

import java.io.Serializable;

public class AddContact implements Serializable {
    int ownerId;
    int contact;
    public AddContact(){}
    public AddContact(int ownerId, int contact)
    {
        this.contact = contact;
        this.ownerId = ownerId;
    }
    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public int getContact() {
        return contact;
    }

    public void setContact(int contact) {
        this.contact = contact;
    }
}
