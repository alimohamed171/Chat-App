package com.iti.jets.common.model.dto.contacts;

import java.io.Serializable;
import java.util.List;

public class AddContactsRequest implements Serializable {
    int ownerId;
    List<String> contacts;
    public AddContactsRequest(){}
    public AddContactsRequest(int ownerId, List<String> contacts)
    {
        this.contacts = contacts;
        this.ownerId = ownerId;
    }
    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getContacts() {
        return contacts;
    }

    public void setContacts(List<String> contacts) {
        this.contacts = contacts;
    }
}
