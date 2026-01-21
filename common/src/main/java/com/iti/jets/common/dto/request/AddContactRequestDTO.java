package com.iti.jets.common.dto.request;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class AddContactRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int ownerId;
    private List<String> contacts;
    private String invitationMessage; // Optional

    public AddContactRequestDTO() {}

    public AddContactRequestDTO(int ownerId, List<String> contacts, String invitationMessage) {
        this.ownerId = ownerId;
        this.contacts = contacts;
        this.invitationMessage = invitationMessage;
    }

    public AddContactRequestDTO(int ownerId, List<String> contacts) {
        this.ownerId = ownerId;
        this.contacts = contacts;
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

    public String getInvitationMessage() {
        return invitationMessage;
    }

    public void setInvitationMessage(String invitationMessage) {
        this.invitationMessage = invitationMessage;
    }

    @Override
    public String toString() {
        return "AddContactRequestDTO{" +
                "ownerId=" + ownerId +
                ", contacts=" + contacts +
                ", invitationMessage='" + invitationMessage + '\'' +
                '}';
    }
}