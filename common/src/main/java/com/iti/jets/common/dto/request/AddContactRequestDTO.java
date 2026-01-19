package com.iti.jets.common.dto.request;

import com.iti.jets.common.dto.model.UserDTO;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
//
//public class AddContactRequestDTO implements Serializable {
//    @Serial
//    private static final long serialVersionUID = 1L;
//
//    private UserDTO ownerUser;
//    private List<String> contacts;
//    private String invitationMessage; // Optional
//
//    public AddContactRequestDTO() {}
//
//    public AddContactRequestDTO(UserDTO ownerUser, List<String> contacts) {
//        this.ownerUser = ownerUser;
//        this.contacts = contacts;
//    }
//
//    public UserDTO getOwnerUser() {
//        return ownerUser;
//    }
//
//    public void setOwnerUser(UserDTO ownerUser) {
//        this.ownerUser = ownerUser;
//    }
//
//    public List<String> getContacts() {
//        return contacts;
//    }
//
//    public void setContacts(List<String> contacts) {
//        this.contacts = contacts;
//    }
//
//    public String getInvitationMessage() {
//        return invitationMessage;
//    }
//
//    public void setInvitationMessage(String invitationMessage) {
//        this.invitationMessage = invitationMessage;
//    }
//
//    @Override
//    public String toString() {
//        return "AddContactRequestDTO{" +
//                "ownerUser=" + ownerUser +
//                ", contacts=" + contacts +
//                ", invitationMessage='" + invitationMessage + '\'' +
//                '}';
//    }
//}

public class AddContactRequestDTO implements Serializable {
    int ownerId;
    List<String> contacts;
    public AddContactRequestDTO(){}
    public AddContactRequestDTO(int ownerId, List<String> contacts)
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