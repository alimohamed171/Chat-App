package com.iti.jets.common.dto.request;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class AddContactRequestDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int ownerId;
    private List<String> contacts;
    private boolean sendEmail;

    public AddContactRequestDTO() {}

    public AddContactRequestDTO(int ownerId, List<String> contacts, boolean sendEmail) {
        this.ownerId = ownerId;
        this.contacts = contacts;
        this.sendEmail = sendEmail;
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

    public boolean isSendEmail() {
        return sendEmail;
    }

    public void setSendEmail(boolean sendEmail) {
        this.sendEmail = sendEmail;
    }

    @Override
    public String toString() {
        return "AddContactRequestDTO{" +
                "ownerId=" + ownerId +
                ", contacts=" + contacts +
                ", sendEmail=" + sendEmail +
                '}';
    }
}