package com.iti.jets.common.dto.response;

import com.iti.jets.common.dto.model.ContactDTO;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class AddContactResponseDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private List<ContactDTO> addedContacts;
    private List<String> failedContacts;

    public AddContactResponseDTO() {}

    public AddContactResponseDTO(List<ContactDTO> addedContacts,
                                 List<String> failedContacts) {

        this.addedContacts = addedContacts;
        this.failedContacts = failedContacts;
    }

    public List<ContactDTO> getAddedContacts() {
        return addedContacts;
    }

    public void setAddedContacts(List<ContactDTO> addedContacts) {
        this.addedContacts = addedContacts;
    }

    public List<String> getFailedContacts() {
        return failedContacts;
    }

    public void setFailedContacts(List<String> failedContacts) {
        this.failedContacts = failedContacts;
    }

    @Override
    public String toString() {
        return "AddContactResponseDTO{" +
                "addedContacts=" + addedContacts +
                ", failedContacts=" + failedContacts +
                '}';
    }
}
