package com.iti.jets.common.dto.response;

import com.iti.jets.common.enums.AddContactStatus;

import java.io.Serial;
import java.io.Serializable;

public class AddContactResponseDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String phoneNumber;
    private AddContactStatus status;
    private String message;

    public AddContactResponseDTO() {}

    public AddContactResponseDTO(String phoneNumber,
                               AddContactStatus status,
                               String message) {
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.message = message;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public AddContactStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
